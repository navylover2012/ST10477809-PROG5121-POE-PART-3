package com.example.chatapp;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import com.google.gson.Gson;
import java.util.HashMap;


/**
 *
 * @author hifi
 */
public class testgson {
 public static void main(String[] args) {
        Gson gson = new Gson();
        HashMap<String, String> data = new HashMap<>();
        data.put("message", "Hello JSON!");
        String json = gson.toJson(data);
        System.out.println(json);
    }
}
