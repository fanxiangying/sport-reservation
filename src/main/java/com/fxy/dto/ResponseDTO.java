package com.fxy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor//全参构造
@NoArgsConstructor//空参构造
public class ResponseDTO {
    private int code;
    private String msg;
    private Object data;

    public static ResponseDTO success() {
        return new ResponseDTO(1,"success",null);
    }

    public static ResponseDTO success(Object data) {

        return new ResponseDTO(1,"success",data);
    }

    public static ResponseDTO error(String msg) {

        return new ResponseDTO(0,msg,null);
    }

    public static ResponseDTO error() {

        return new ResponseDTO(0,"error",null);
    }
}
