package com.example.bankloan.endpoint;

import com.example.bankloan.service.LoanService;

import com.example.bankloan.soap.contract.*;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.ws.server.endpoint.annotation.Endpoint;

import org.springframework.ws.server.endpoint.annotation.PayloadRoot;

import org.springframework.ws.server.endpoint.annotation.RequestPayload;

import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.List;

@Endpoint
public class LoanEndpoint {

    // This must be exactly the same NAMESPACE as we defined in the XSD file
    private static final String NAMESPACE_URI = "http://www.example.com/bankloan/soap";

    @Autowired
    private LoanService loanService;

    // Handle loan request
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "addLoanRequest")
    @ResponsePayload
    public AddLoanResponse addLoan(@RequestPayload AddLoanRequest request) {
        return loanService.addLoan(request);
    }

    // Handle loan inquiry request
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getLoanByIdRequest")
    @ResponsePayload
    public GetLoanByIdResponse getLoan(@RequestPayload GetLoanByIdRequest request) {
        GetLoanByIdResponse response = new GetLoanByIdResponse();
        response.setLoanInfo(loanService.getLoanById(request.getLoanId()));
        return response;
    }

    // 3. Handle the status update request
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "updateLoanStatusRequest")
    @ResponsePayload
    public UpdateLoanStatusResponse updateLoanStatus(@RequestPayload UpdateLoanStatusRequest request) {
        UpdateLoanStatusResponse response = new UpdateLoanStatusResponse();
// Call the service and get the status
        ServiceStatus status = loanService.updateLoanStatus(request.getLoanId(), request.isIsApproved());
        response.setServiceStatus(status);
        return response;
    }

    // 4. Handle the delete request
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "deleteLoanRequest")
    @ResponsePayload
    public DeleteLoanResponse deleteLoan(@RequestPayload DeleteLoanRequest request) {
        DeleteLoanResponse response = new DeleteLoanResponse();
        ServiceStatus status = loanService.deleteLoan(request.getLoanId());
        response.setServiceStatus(status);
        return response;
    }

    // 5. Handle loan list request
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getAllLoansByNationalIdRequest")
    @ResponsePayload
    public GetAllLoansByNationalIdResponse getAllLoans(@RequestPayload GetAllLoansByNationalIdRequest request) {
        GetAllLoansByNationalIdResponse response = new GetAllLoansByNationalIdResponse();

        List<LoanInfo> loanList = loanService.getAllLoansByNationalId(request.getNationalId());

// Important: In JAXB generated classes, there is no set method for lists!
// You must use getLoanInfo().addAll().
        response.getLoanInfo().addAll(loanList);

        return response;
    }


    // [FEATURE 6] Handle file upload
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "uploadNationalIdRequest")
    @ResponsePayload
    public UploadNationalIdResponse uploadFile(@RequestPayload UploadNationalIdRequest request) {
        UploadNationalIdResponse response = new UploadNationalIdResponse();

        ServiceStatus status = loanService.uploadFile(
                request.getLoanId(),
                request.getFileContent(), // This field is of type DataHandler
                request.getFileName()
        );

        response.setServiceStatus(status);
        return response;
    }


}