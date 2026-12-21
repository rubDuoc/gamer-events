package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.client.Respuestas;
import com.duoc.gamer_events_web.model.MarcaForm;
import com.duoc.gamer_events_web.security.UsuarioSesion;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// [Privada, solo EMPRESA] la empresa gestiona sus marcas: que informacion publica, en que secciones se muestra
// su publicidad y en que eventos estara presente. La ruta /empresa/** esta protegida en WebSecurityConfig
// y el backend vuelve a exigir el rol EMPRESA y que la marca sea de la empresa.
@Controller
public class EmpresaController {

    private static final String PAGINA = "redirect:/empresa/marcas";

    private final BackendClient backendClient;

    public EmpresaController(BackendClient backendClient) {
        this.backendClient = backendClient;
    }

    // Lista de marcas y formulario: vacio para crear, o con los datos de la marca a editar
    @GetMapping("/empresa/marcas")
    public String marcas(@RequestParam(required = false) Long editar, @AuthenticationPrincipal UsuarioSesion empresa,
                         Model model) {
        List<Respuestas.Marca> marcas = backendClient.misMarcas(empresa.token());
        MarcaForm form = marcas.stream().filter(m -> m.id().equals(editar)).findFirst()
                .map(MarcaForm::de).orElseGet(MarcaForm::new);
        model.addAttribute("marcaForm", form);
        model.addAttribute("editando", form.getNombre() != null ? editar : null);
        return cargar(empresa, marcas, model);
    }

    @PostMapping("/empresa/marcas")
    public String crear(@Valid @ModelAttribute MarcaForm marcaForm, BindingResult result,
                        @AuthenticationPrincipal UsuarioSesion empresa, Model model, RedirectAttributes flash) {
        return guardar(marcaForm, result, empresa, model, flash, null);
    }

    @PostMapping("/empresa/marcas/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute MarcaForm marcaForm, BindingResult result,
                             @AuthenticationPrincipal UsuarioSesion empresa, Model model, RedirectAttributes flash) {
        return guardar(marcaForm, result, empresa, model, flash, id);
    }

    @PostMapping("/empresa/marcas/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @AuthenticationPrincipal UsuarioSesion empresa, RedirectAttributes flash) {
        try {
            backendClient.eliminarMarca(empresa.token(), id);
            flash.addFlashAttribute("mensaje", "Marca eliminada");
        } catch (HttpClientErrorException.NotFound e) {
            flash.addFlashAttribute("error", MensajesApi.de(e));
        }
        return PAGINA;
    }

    private String guardar(MarcaForm form, BindingResult result, UsuarioSesion empresa, Model model,
                           RedirectAttributes flash, Long id) {
        if (!result.hasErrors()) {
            try {
                if (id == null) {
                    backendClient.crearMarca(empresa.token(), form);
                } else {
                    backendClient.actualizarMarca(empresa.token(), id, form);
                }
                flash.addFlashAttribute("mensaje", "Marca " + form.getNombre() + (id == null ? " creada" : " actualizada"));
                return PAGINA;
            } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.Conflict
                     | HttpClientErrorException.NotFound e) {
                result.reject("api", MensajesApi.de(e));
            }
        }
        model.addAttribute("editando", id);
        return cargar(empresa, backendClient.misMarcas(empresa.token()), model);
    }

    private String cargar(UsuarioSesion empresa, List<Respuestas.Marca> marcas, Model model) {
        model.addAttribute("marcas", marcas);
        model.addAttribute("eventos", backendClient.eventos(empresa.token(), null, null, null));
        return "empresa-marcas";
    }
}
