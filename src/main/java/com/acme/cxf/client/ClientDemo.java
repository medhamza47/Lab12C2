package com.acme.cxf.client;

import com.acme.cxf.Server;
import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import com.acme.cxf.security.UTPasswordCallback;
import jakarta.xml.ws.Service;
import java.net.URI;
import java.util.Map;
import javax.xml.namespace.QName;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.common.ConfigurationConstants;
import org.apache.wss4j.dom.WSConstants;

public class ClientDemo {
    public static void main(String[] args) throws Exception {
        boolean secure = args.length > 0 && "secure".equals(args[0]);
        String password = secure ? System.getenv("SOAP_PASSWORD") : null;
        if (secure && (password == null || password.isBlank())) {
            throw new IllegalStateException("Définir SOAP_PASSWORD pour le client sécurisé.");
        }

        String path = secure ? "hello-secure" : "hello";
        var wsdl = URI.create(Server.BASE_URL + path + "?wsdl").toURL();
        var serviceName = new QName(HelloService.NAMESPACE, "HelloService");
        var portName = new QName(HelloService.NAMESPACE, "HelloServicePort");
        HelloService port = Service.create(wsdl, serviceName).getPort(portName, HelloService.class);

        try (Client client = ClientProxy.getClient(port)) {
            if (secure) {
                client.getOutInterceptors().add(new WSS4JOutInterceptor(Map.of(
                    ConfigurationConstants.ACTION, ConfigurationConstants.USERNAME_TOKEN,
                    ConfigurationConstants.USER, "student",
                    ConfigurationConstants.PASSWORD_TYPE, WSConstants.PW_TEXT,
                    ConfigurationConstants.PW_CALLBACK_REF, new UTPasswordCallback("student", password)
                )));
            }
            System.out.println(port.sayHello("ClientJava"));
            Person person = port.findPersonById("P-777");
            System.out.printf("%s · %s · %d ans%n", person.getId(), person.getName(), person.getAge());
        }
    }
}
