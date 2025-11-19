package com.cardiff.comm.controller;

import com.cardiff.comm.model.Organisation;
import com.cardiff.comm.model.SubCategory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MapController {

    //Mock main street data
    @GetMapping("/mainStreet")
    public List<Organisation> getMainStreet() {
        return List.of(
                new Organisation("020000","Community Center",100,50,List.of("020100","020200")),
                new Organisation("040000","Library",250,50,List.of("040100"))
        );
    }

    private static final Map<String, List<SubCategory>> secondaryStreet = Map.of(
            "020100",List.of(new SubCategory("020100","Sport Street",100,150), new SubCategory("020101","Sport Center",250,150)),
            "020200",List.of(new SubCategory("020200","Book Street",100,300),new SubCategory("020201","Book Shop",250,300)),
            "040100", List.of(new SubCategory("040100","Library Street",100,150),new SubCategory("040101","Library Hall",250,150))
    );
    //Mock data for secondary street
    @GetMapping("/secondaryStreet/{subId}")
    public List<SubCategory> getSecondaryStreet( @PathVariable String subId) {
        return secondaryStreet.getOrDefault(subId,List.of());
    }

}
