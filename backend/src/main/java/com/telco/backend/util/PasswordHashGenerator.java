package com.telco.backend.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println("admin      = " + encoder.encode("Admin*123"));
        System.out.println("agente1    = " + encoder.encode("Agente*123"));
        System.out.println("back1      = " + encoder.encode("Back*123"));
        System.out.println("supervisor1= " + encoder.encode("Sup*123"));
    }
}