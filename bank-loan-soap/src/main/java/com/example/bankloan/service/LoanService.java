package com.example.bankloan.service;


import com.example.bankloan.entity.LoanEntity;
import com.example.bankloan.exception.ServiceCustomException;
import com.example.bankloan.repository.LoanRepository;

import com.example.bankloan.soap.contract.AddLoanRequest;
import com.example.bankloan.soap.contract.AddLoanResponse;
import com.example.bankloan.soap.contract.LoanInfo;
import com.example.bankloan.soap.contract.ServiceStatus;
import jakarta.activation.DataHandler;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LoanService {

    @Autowired
    private LoanRepository repository;

    // Loan Registration Method
    public AddLoanResponse addLoan(AddLoanRequest request) {
// 1. Convert Request (SOAP) to Entity (DB)
        LoanEntity entity = new LoanEntity();
        entity.setApplicantName(request.getApplicantName());
        entity.setNationalId(request.getNationalId());
        entity.setAmount(request.getAmount());
        entity.setStatus("PENDING"); // Default Status
// 2. Save to database
        LoanEntity savedEntity = repository.save(entity);

// 3. Prepare response
        AddLoanResponse response = new AddLoanResponse();

// Create status object
        ServiceStatus serviceStatus = new ServiceStatus();
        serviceStatus.setStatusCode("SUCCESS");
        serviceStatus.setMessage("Loan Application Received Successfully");
        response.setServiceStatus(serviceStatus);

// Convert the saved Entity to LoanInfo (SOAP Object)
        LoanInfo loanInfo = new LoanInfo();
        BeanUtils.copyProperties(savedEntity, loanInfo);
        loanInfo.setLoanId(savedEntity.getId());

        response.setLoanInfo(loanInfo);

        return response;
    }

    // Loan inquiry method
    public LoanInfo getLoanById(long loanId) {
        LoanEntity entity = repository.findById(loanId)
                .orElseThrow(() -> new ServiceCustomException("Loan not found with id: " + loanId));

        LoanInfo loanInfo = new LoanInfo();
        BeanUtils.copyProperties(entity, loanInfo);
        loanInfo.setLoanId(entity.getId());

        return loanInfo;
    }


    // 3. Service Status Update
    public ServiceStatus updateLoanStatus(long loanId, boolean isApproved) {
        ServiceStatus serviceStatus = new ServiceStatus();

// Check for loan existence
        LoanEntity entity = repository.findById(loanId).orElse(null);
        if (entity == null) {
            serviceStatus.setStatusCode("NOT_FOUND");
            serviceStatus.setMessage("Loan with id " + loanId + " not found.");
            return serviceStatus;
        }

// Change status
        if (isApproved) {
            entity.setStatus("APPROVED");
        } else {
            entity.setStatus("REJECTED");
        }
        repository.save(entity);

        serviceStatus.setStatusCode("SUCCESS");
        serviceStatus.setMessage("Loan status updated to " + entity.getStatus());
        return serviceStatus;
    }

    // 4. Loan removal service
    public ServiceStatus deleteLoan(long loanId) {
        ServiceStatus serviceStatus = new ServiceStatus();

        if (!repository.existsById(loanId)) {
            serviceStatus.setStatusCode("NOT_FOUND");
            serviceStatus.setMessage("Loan not found cannot delete.");
            return serviceStatus;
        }

        repository.deleteById(loanId);

        serviceStatus.setStatusCode("SUCCESS");
        serviceStatus.setMessage("Loan deleted successfully.");
        return serviceStatus;
    }

    // 5. One person's loan list service
    public List<LoanInfo> getAllLoansByNationalId(String nationalId) {
        List<LoanEntity> entities = repository.findByNationalId(nationalId);
        List<LoanInfo> loanInfoList = new ArrayList<>();

// Convert Entity list to SOAP Object list
        for (LoanEntity entity : entities) {
            LoanInfo info = new LoanInfo();
            BeanUtils.copyProperties(entity, info);
            info.setLoanId(entity.getId()); // Don't forget to set the ID manually
            loanInfoList.add(info);
        }

        return loanInfoList;
    }


    // Helper method for saving a file
    public ServiceStatus uploadFile(long loanId, DataHandler dataHandler, String fileName) {
        ServiceStatus serviceStatus = new ServiceStatus();

// Check if a loan exists
        if (!repository.existsById(loanId)) {
            serviceStatus.setStatusCode("NOT_FOUND");
            serviceStatus.setMessage("Loan not found.");
            return serviceStatus;
        }

        try {
// Read file stream
            java.io.InputStream inputStream = dataHandler.getInputStream();

// Save file (here we only print to the console so as not to clutter up the space)
// In the real project: Files.copy(inputStream, Paths.get("uploads/" + fileName));
            System.out.println(">>> Starting file upload for Loan ID: " + loanId);
            System.out.println(">>> File Name: " + fileName);
            System.out.println(">>> File Content Type: " + dataHandler.getContentType());

// Storage simulation
            byte[] bytes = inputStream.readAllBytes();
            System.out.println(">>> File Size: " + bytes.length + " bytes");

            serviceStatus.setStatusCode("SUCCESS");
            serviceStatus.setMessage("File uploaded successfully. Size: " + bytes.length);

        } catch (Exception e) {
            e.printStackTrace();
            serviceStatus.setStatusCode("ERROR");
            serviceStatus.setMessage("File upload failed: " + e.getMessage());
        }

        return serviceStatus;
    }


}
