
package com.marksandspencer.product.controller;


import com.marksandspencer.utils.domain.UiTabData;
import com.marksandspencer.product.exception.ValidationException;
import com.marksandspencer.utils.raml.RamlParser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class ProductUIController {

   /* @Autowired
    private ProductUIServiceImpl productUIServiceImpl;*/

    private final String ramlFolderPath = "/contract/raml";

    private final String exampleFolderPath = "/contract/raml/responses";


    @RequestMapping(value = "/gettabdata", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<List<UiTabData>> getSteamingFile() throws IOException {
        List<UiTabData> uiDataList = new ArrayList<UiTabData>();
        UiTabData uiProductData = null;

        try {
            String text = null;
            File dirForRml = new File(ramlFolderPath);
            File dirForExample = new File(exampleFolderPath);
            System.out.println("dirForRml.getCanonicalPath()"+dirForRml.getCanonicalPath());
            System.out.println("dirForRml.getAbsolutePath()"+dirForRml.getAbsolutePath());
            List<String> allLines = Files.readAllLines(Paths.get(dirForRml.getCanonicalPath() + "/" + "api.raml"));
            uiDataList =  RamlParser.getRmlparser(allLines, dirForExample.getCanonicalPath());

        } catch (IOException e) {
            e.printStackTrace();
            throw new ValidationException("Unable to read file Contents" + e.getMessage());
        }
        return new ResponseEntity<>(uiDataList, HttpStatus.OK);
    }
}


