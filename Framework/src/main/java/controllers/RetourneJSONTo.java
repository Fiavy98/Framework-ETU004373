package controllers;

import java.util.ArrayList;
import java.util.List;

import ControllerPerso.Controller;
import ControllerPerso.Mapping;
import ControllerPerso.Json;

@Controller
public class RetourneJSONTo {

    @Json
    @Mapping(value = "toJson", method = "GET")
    public Object json() {
        return new Personne(3, "Rakoto 3",4444);
    }

}