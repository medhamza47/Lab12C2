package com.acme.cxf.security;

import java.io.IOException;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import org.apache.wss4j.common.ext.WSPasswordCallback;

public class UTPasswordCallback implements CallbackHandler {
    private final String username;
    private final String password;

    public UTPasswordCallback(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
        for (Callback callback : callbacks) {
            if (!(callback instanceof WSPasswordCallback request)) {
                throw new UnsupportedCallbackException(callback);
            }
            if (!username.equals(request.getIdentifier()) || request.getUsage() != WSPasswordCallback.USERNAME_TOKEN) {
                throw new IOException("Identifiant SOAP inconnu");
            }
            request.setPassword(password);
        }
    }
}
