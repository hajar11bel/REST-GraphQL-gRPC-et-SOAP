package ma.formations.multiconnector.presentation.soap;

import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CxfConfig {

    @Bean
    public Endpoint bankEndpoint(Bus bus, BankSoapController controller) {
        EndpointImpl endpoint = new EndpointImpl(bus, controller);
        endpoint.publish("/BankService");
        return endpoint;
    }
}
