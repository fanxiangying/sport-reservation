package com.fxy.controller;

import com.fxy.util.ImageCodeUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
public class CodeController {
    @RequestMapping("/getCode")
    public void getCode(HttpServletResponse response){
        ImageCodeUtils imageCodeUtils = new ImageCodeUtils(120,40);
        try{
            imageCodeUtils.write(response.getOutputStream());
        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }
}
