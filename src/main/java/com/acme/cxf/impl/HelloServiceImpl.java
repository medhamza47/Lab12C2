package com.acme.cxf.impl;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import jakarta.jws.WebService;

@WebService(
    endpointInterface = "com.acme.cxf.api.HelloService",
    targetNamespace = HelloService.NAMESPACE,
    serviceName = "HelloService",
    portName = "HelloServicePort"
)
public class HelloServiceImpl implements HelloService {
    @Override
    public String sayHello(String name) {
        String recipient = name == null || name.isBlank() ? "inconnu" : name.trim();
        return "Bonjour, " + recipient;
    }

    @Override
    public Person findPersonById(String id) {
        return new Person(id, "Ada Lovelace", 36);
    }
}
