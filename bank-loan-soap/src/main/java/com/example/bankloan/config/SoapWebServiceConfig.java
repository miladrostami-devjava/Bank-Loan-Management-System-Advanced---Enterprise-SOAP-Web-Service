package com.example.bankloan.config;

import com.example.bankloan.security.SecurityCallbackHandler;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.server.endpoint.adapter.DefaultMethodEndpointAdapter;
import org.springframework.ws.server.endpoint.adapter.method.MarshallingPayloadMethodProcessor;
import org.springframework.ws.server.endpoint.adapter.method.MethodArgumentResolver;
import org.springframework.ws.server.endpoint.adapter.method.MethodReturnValueHandler;
import org.springframework.ws.server.endpoint.interceptor.PayloadLoggingInterceptor;
import org.springframework.ws.soap.saaj.SaajSoapMessageFactory;
import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.ArrayList;
import java.util.List;

@EnableWs
@Configuration
// To add Interceptors we need to inherit from WsConfigurerAdapter
public class SoapWebServiceConfig extends WsConfigurerAdapter {

    // [FEATURE 4] Inject the security handler we created
    private final SecurityCallbackHandler securityCallbackHandler;

    public SoapWebServiceConfig(SecurityCallbackHandler securityCallbackHandler) {
        this.securityCallbackHandler = securityCallbackHandler;
    }

    // ============================================================
    // MTOM Configuration (Updated for Spring Boot 3 / Spring WS 4)
    // ============================================================

    // 1. Message Factory (Cleaned up, removed setMtomEnabled as it is deprecated/removed)
    @Bean
    public SaajSoapMessageFactory messageFactory() {
        return new SaajSoapMessageFactory();
    }

    // 2. Jaxb2Marshaller: This is where we ENABLE MTOM now
    @Bean
    public Jaxb2Marshaller serverMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        // Point to the package where generated classes are located
        marshaller.setContextPath("com.example.bankloan.soap.contract");
        // [FEATURE 6] Enable MTOM here
        marshaller.setMtomEnabled(true);
        return marshaller;
    }

    // 3. Adapter: Connects the Marshaller (with MTOM) to the endpoint processing
    @Bean
    public DefaultMethodEndpointAdapter defaultMethodEndpointAdapter(Jaxb2Marshaller marshaller) {
        DefaultMethodEndpointAdapter adapter = new DefaultMethodEndpointAdapter();

        MarshallingPayloadMethodProcessor processor = new MarshallingPayloadMethodProcessor(marshaller);

        List<MethodArgumentResolver> argumentResolvers = new ArrayList<>();
        argumentResolvers.add(processor);

        List<MethodReturnValueHandler> returnValueHandlers = new ArrayList<>();
        returnValueHandlers.add(processor);

        adapter.setMethodArgumentResolvers(argumentResolvers);
        adapter.setMethodReturnValueHandlers(returnValueHandlers);

        return adapter;
    }

    // 4. Dispatcher Servlet: Links to the message factory
    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext context) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);
        servlet.setMessageFactoryBeanName("messageFactory");
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    // ============================================================
    // WSDL & Schema Configuration
    // ============================================================

    @Bean(name = "loans")
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema loanSchema) {
        DefaultWsdl11Definition wsdl11Definition = new DefaultWsdl11Definition();
        wsdl11Definition.setPortTypeName("LoanPort");
        wsdl11Definition.setLocationUri("/ws");
        wsdl11Definition.setTargetNamespace("http://www.example.com/bankloan/soap");
        wsdl11Definition.setSchema(loanSchema);
        return wsdl11Definition;
    }

    @Bean
    public XsdSchema loanSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/loan-service.xsd"));
    }

    // ============================================================
    // Interceptors (Logging, Validation, Security)
    // ============================================================

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {

        // 1. [FEATURE 2] Logging: Record request and response logs
        PayloadLoggingInterceptor loggingInterceptor = new PayloadLoggingInterceptor();
        loggingInterceptor.setLogRequest(true);
        loggingInterceptor.setLogResponse(true);
        interceptors.add(loggingInterceptor);

        // 2. [FEATURE 3] Validation: Automatic validation according to XSD
        PayloadValidatingInterceptor validatingInterceptor = new PayloadValidatingInterceptor();
        validatingInterceptor.setSchema(new ClassPathResource("xsd/loan-service.xsd"));
        validatingInterceptor.setValidateRequest(true);
        validatingInterceptor.setValidateResponse(true);

        // It is responsible for reading the XSD file and turning on the validation engine (XmlValidator).
        try {
            validatingInterceptor.afterPropertiesSet();
        } catch (Exception e) {
            throw new RuntimeException("Could not initialize validator", e);
        }

        interceptors.add(validatingInterceptor);

        // 3. [FEATURE 4] Security: Enable Username/Password Authentication
        interceptors.add(securityInterceptor());
    }

    // Helper method for creating security settings
    @Bean
    public Wss4jSecurityInterceptor securityInterceptor() {
        Wss4jSecurityInterceptor securityInterceptor = new Wss4jSecurityInterceptor();
        // Set the authentication type: UsernameToken Plain Text
        securityInterceptor.setValidationActions("UsernameToken");
        securityInterceptor.setValidationCallbackHandler(securityCallbackHandler);

        return securityInterceptor;
    }
}