package com.example.bankloan.client;


import com.example.bankloan.soap.contract.*;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.client.core.SoapActionCallback;

// [FEATURE 5] Client: A class for sending requests to the SOAP service
public class LoanClient extends WebServiceGatewaySupport {

    public GetLoanByIdResponse getLoanStatus(long loanId) {
        GetLoanByIdRequest request = new GetLoanByIdRequest();
        request.setLoanId(loanId);

// Send request and receive response (Marshal & Send & Receive & Unmarshal)
// First argument: Service address
// Second argument: Request object
// Third argument (optional): SOAP Action (if the service requires it)
        return (GetLoanByIdResponse) getWebServiceTemplate()
                .marshalSendAndReceive("http://localhost:8181/ws", request);
    }
}