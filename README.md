# TP 12 · Service SOAP avec Apache CXF

Service SOAP Java 17 avec JAX-WS, un modèle JAXB et un serveur Jetty embarqué.
Apache CXF génère le WSDL à partir de l’interface `HelloService`.

## Démarrer le serveur

Prérequis : Java 17 et Maven 3.9. Choisir un mot de passe pour le compte local
`student` et définir `SOAP_PASSWORD` dans les deux terminaux utilisés par le
serveur et le client.

```powershell
$env:SOAP_PASSWORD = 'mot-de-passe-local'
mvn compile exec:java '-Dexec.mainClass=com.acme.cxf.Server'
```

Sous Bash, utiliser `export SOAP_PASSWORD='mot-de-passe-local'`, puis la même
commande Maven.

| WSDL local | Accès |
|---|---|
| `http://localhost:8080/services/hello?wsdl` | SOAP simple |
| `http://localhost:8080/services/hello-secure?wsdl` | SOAP avec WS-Security UsernameToken |

Les opérations `SayHello(name)` et `FindPerson(id)` renvoient respectivement
une salutation et une fiche JAXB de démonstration.

## Client Java ou SoapUI

```powershell
mvn compile exec:java '-Dexec.mainClass=com.acme.cxf.client.ClientDemo'
mvn compile exec:java '-Dexec.mainClass=com.acme.cxf.client.ClientDemo' '-Dexec.args=secure'
```

Dans SoapUI, importer le WSDL voulu. Pour le service sécurisé, configurer un
UsernameToken sortant de type PasswordText, avec `student` et la valeur de
`SOAP_PASSWORD`. Les deux endpoints sont prévus pour un usage local.
