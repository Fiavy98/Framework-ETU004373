package controllers;

import ControllerPerso.Controller;
import ControllerPerso.Mapping;
import ControllerPerso.ModelView;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
public class TestController {

    @Mapping(value = "zeze", method = "GET")
    public ModelView zeze() {
        ModelView mv = new ModelView("emp/list");
        mv.addData("ETU", "004373");
        mv.addData("nom", "Accueil");
        return mv;
    }

    @Mapping(value = "LsControlleur", method = "GET")
    public void listeContrôleurs(HttpServletResponse response) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().println("<h1>Contrôleurs</h1><ul><li>controllers.A</li><li>controllers.C</li><li>controllers.TestController</li><li>controllers.RetourneJSON</li><li>patients.PatientController</li></ul>");
    }

    @Mapping(value = "__mappings__", method = "GET")
    public void mappings(HttpServletResponse response) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().println("<h1>Gestion des mappings</h1><p>Mappings actifs: zeze, andrana, profil, jsonReponse, nEwMeth, login</p>");
    }

    @Mapping(value = "andrana", method = "GET")
    public ModelView andrana() {
        ModelView mv = new ModelView("emp/list");
        mv.addData("ETU", "004373");
        mv.addData("nom", "Tsinjo");
        return mv;
    }

    @Mapping(value = "profil", method = "GET")
    public ModelView profil() {
        ModelView mv = new ModelView("emp/profil");
        mv.addData("titre", "Page Profil");
        return mv;
    }
}