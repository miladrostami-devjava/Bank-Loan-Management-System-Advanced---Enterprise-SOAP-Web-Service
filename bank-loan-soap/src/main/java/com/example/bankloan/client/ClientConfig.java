package com.example.bankloan.client;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

@Configuration
public class ClientConfig {

    // XML <-> Java converter definition
    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
// Package path where the (generated) JAXB classes are
        marshaller.setContextPath("com.example.bankloan.soap.contract");
        return marshaller;
    }

    // Create a client bean
    @Bean
    public LoanClient loanClient(Jaxb2Marshaller marshaller) {
        LoanClient client = new LoanClient();
        client.setDefaultUri("http://localhost:8181/ws");
        client.setMarshaller(marshaller);
        client.setUnmarshaller(marshaller);
        return client;
    }
}