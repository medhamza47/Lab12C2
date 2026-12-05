package com.acme.cxf;

import com.acme.cxf.impl.HelloServiceImpl;
import com.acme.cxf.security.UTPasswordCallback;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import org.apache.cxf.Bus;
import org.apache.cxf.BusFactory;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;
import org.apache.wss4j.common.ConfigurationConstants;
import org.apache.wss4j.dom.WSConstants;

public class Server {
    public static final String BASE_URL = "http://localhost:8080/services/";

    public static void main(String[] args) throws InterruptedException {
        String password = System.getenv("SOAP_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Définir SOAP_PASSWORD avant de démarrer le serveur.");
        }

        Bus bus = BusFactory.newInstance().createBus();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> bus.shutdown(true)));

        endpoint(bus, "hello").create();

        var secured = endpoint(bus, "hello-secure");
        secured.getInInterceptors().add(new WSS4JInInterceptor(Map.of(
            ConfigurationConstants.ACTION, ConfigurationConstants.USERNAME_TOKEN,
            ConfigurationConstants.PASSWORD_TYPE, WSConstants.PW_TEXT,
            ConfigurationConstants.PW_CALLBACK_REF, new UTPasswordCallback("student", password)
        )));
        secured.create();

        System.out.println("WSDL : " + BASE_URL + "hello?wsdl");
        System.out.println("WSDL sécurisé : " + BASE_URL + "hello-secure?wsdl");
        new CountDownLatch(1).await();
    }

    private static JaxWsServerFactoryBean endpoint(Bus bus, String path) {
        var factory = new JaxWsServerFactoryBean();
        factory.setBus(bus);
        factory.setServiceBean(new HelloServiceImpl());
        factory.setAddress(BASE_URL + path);
        return factory;
    }
}
