package com.example.bankloan.exception;


import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

// [FEATURE 1] Error Handling: This annotation causes
// this Exception to be automatically converted to a SOAP
// Fault (equivalent to HTTP 400/500) whenever it is thrown.
@SoapFault(faultCode = FaultCode.CLIENT, faultStringOrReason = "Loan Not Found / Invalid Data")
public class ServiceCustomException extends RuntimeException {

    public ServiceCustomException(String message) {
        super(message);
    }
}
