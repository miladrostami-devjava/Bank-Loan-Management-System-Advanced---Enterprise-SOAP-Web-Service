
# Bank Loan Management System - Enterprise SOAP Web Service

This project is a comprehensive **Contract-First SOAP Web Service** implemented using **Java 21**, **Spring Boot 3**, and **PostgreSQL**. It simulates a real-world banking scenario for managing loan applications, inquiries, approvals, and document uploads with enterprise-grade security and validation.

Unlike RESTful APIs, this project follows a **SOAP operation-oriented architecture**, where each business capability is exposed as a dedicated SOAP operation defined in an **XSD contract**.

---

## 🛠 Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.x (Spring Web Services)
- **Database:** PostgreSQL
- **Build Tool:** Maven
- **Protocols:** SOAP 1.1, WSDL 1.1, XSD
- **Security:** WS-Security (WSS4J)
- **Utilities:** Lombok, JAXB
- **Testing:** MockWebServiceClient

---

## 📂 Project Structure

The project follows a clean layered architecture, separating the **SOAP contract**, **endpoint layer**, **business logic**, and **data access**.

```text
src
├── main
│   ├── java
│   │   └── com
│   │       └── example
│   │           └── bankloan
│   │               ├── BankLoanApplication.java
│   │               ├── client        # SOAP Client (Consumer)
│   │               ├── config        # SOAP & Security Configuration
│   │               ├── endpoint      # SOAP Endpoints (Controller equivalent)
│   │               ├── entity        # JPA Entities
│   │               ├── exception     # SOAP Fault handling
│   │               ├── repository    # Spring Data repositories
│   │               ├── security      # WS-Security Callback Handlers
│   │               └── service       # Business logic layer
│   └── resources
│       ├── application.properties
│       └── xsd
│           └── loan-service.xsd      # SOAP contract (XSD)
└── pom.xml

```





![Successful Add Loan Response](images/1-success-addLoan.jpg)




![Database for Add Loan](images/2-db.jpg)




![SOAP Request Headers](images/3-HeadersSoapRequest.jpg)




![Get Loan Response](images/4-getLoan.jpg)



![SOAP Validator](images/5-validator-soap.jpg)



![SOAP Security](images/6-security%20sop.jpg)



![Upload National ID](images/7-upload-soap.jpg)



![Update Loan Status](images/8-%20updatestatus.jpg)












---

## 🧩 Core Features

This project implements standard enterprise SOAP patterns:

1. **Standard Error Handling (SOAP Faults):**
* Replaces HTTP error codes with XML `SOAP-ENV:Fault`.
* Handles Business errors (e.g., *Loan Not Found*) and System errors gracefully.


2. **Logging & Interceptors:**
* Full request/response logging using `PayloadLoggingInterceptor`.
* Crucial for debugging and auditing XML traffic.


3. **Automatic XSD Validation:**
* Uses `PayloadValidatingInterceptor` to check incoming XML against the XSD schema.
* Invalid requests are rejected *before* reaching the business logic.


4. **WS-Security (WSS4J):**
* Authentication is decoupled from the transport layer (HTTP).
* Credentials are validated via `SecurityCallbackHandler` in the SOAP Header.


5. **MTOM (Message Transmission Optimization Mechanism):**
* Optimized binary transfer for large files (e.g., National ID images).
* Sends binary data as attachments to avoid Base64 overhead.



---

## 🔐 Security Credentials

This service is strictly secured using **WS-Security UsernameToken Profile**.
Every request **must** include a `SOAP Header` containing valid credentials.

| Key | Value |
| --- | --- |
| **Username** | `admin` |
| **Password** | `admin123` |

---

## 🚀 How to Run

1. **Database Setup:**
   Make sure PostgreSQL is running and configure `src/main/resources/application.properties` with your credentials.
2. **Build the Project:**
```bash
mvn clean install

```


3. **Run the Application:**
```bash
mvn spring-boot:run

```


4. **Access WSDL:**
   Open your browser or SOAP client (like Postman/SoapUI) and access:
   `http://localhost:8181/ws/loans.wsdl`

---

## 📡 API Operations & Examples

**Endpoint URL:** `http://localhost:8181/ws`

### 1. Add Loan (Create Application)

Registers a new loan application.

**Request:**

```xml
<soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)"
                  xmlns:tns="[http://www.example.com/bankloan/soap](http://www.example.com/bankloan/soap)"
                  xmlns:wsse="[http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd](http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd)">
   <soapenv:Header>
      <wsse:Security>
         <wsse:UsernameToken>
            <wsse:Username>admin</wsse:Username>
            <wsse:Password>admin123</wsse:Password>
         </wsse:UsernameToken>
      </wsse:Security>
   </soapenv:Header>
   <soapenv:Body>
      <tns:addLoanRequest>
         <tns:applicantName>Reza Mohammadi</tns:applicantName>
         <tns:nationalId>1234567890</tns:nationalId>
         <tns:amount>100000000</tns:amount>
      </tns:addLoanRequest>
   </soapenv:Body>
</soapenv:Envelope>

```

### 2. Get Loan By ID (Secured Inquiry)

Retrieves the details of a specific loan application.

**Request:**

```xml
<soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)"
                  xmlns:tns="[http://www.example.com/bankloan/soap](http://www.example.com/bankloan/soap)"
                  xmlns:wsse="[http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd](http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd)">
   <soapenv:Header>
      <wsse:Security>
         <wsse:UsernameToken>
            <wsse:Username>admin</wsse:Username>
            <wsse:Password>admin123</wsse:Password>
         </wsse:UsernameToken>
      </wsse:Security>
   </soapenv:Header>
   <soapenv:Body>
      <tns:getLoanByIdRequest>
         <tns:loanId>1</tns:loanId>
      </tns:getLoanByIdRequest>
   </soapenv:Body>
</soapenv:Envelope>

```

**Response:**

```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)">
    <SOAP-ENV:Body>
        <ns2:getLoanByIdResponse xmlns:ns2="[http://www.example.com/bankloan/soap](http://www.example.com/bankloan/soap)">
            <ns2:loanInfo>
                <ns2:loanId>1</ns2:loanId>
                <ns2:applicantName>Reza Mohammadi</ns2:applicantName>
                <ns2:amount>1.0E8</ns2:amount>
                <ns2:status>PENDING</ns2:status>
            </ns2:loanInfo>
        </ns2:getLoanByIdResponse>
    </SOAP-ENV:Body>
</SOAP-ENV:Envelope>

```

### 3. Update Loan Status

Allows an admin to Approve or Reject a loan.

**Request:**

```xml
<soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)"
                  xmlns:tns="[http://www.example.com/bankloan/soap](http://www.example.com/bankloan/soap)"
                  xmlns:wsse="[http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd](http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd)">
   <soapenv:Header>
      <wsse:Security>
         <wsse:UsernameToken>
            <wsse:Username>admin</wsse:Username>
            <wsse:Password>admin123</wsse:Password>
         </wsse:UsernameToken>
      </wsse:Security>
   </soapenv:Header>
   <soapenv:Body>
      <tns:updateLoanStatusRequest>
         <tns:loanId>1</tns:loanId>
         <tns:isApproved>true</tns:isApproved>
      </tns:updateLoanStatusRequest>
   </soapenv:Body>
</soapenv:Envelope>

```

### 4. File Upload (MTOM / Base64)

Allows uploading documents (e.g., National ID).
*Note: Ensure the Base64 string does not contain newlines.*

**Request:**

```xml
<soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)"
                  xmlns:tns="[http://www.example.com/bankloan/soap](http://www.example.com/bankloan/soap)"
                  xmlns:wsse="[http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd](http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd)">
   <soapenv:Header>
      <wsse:Security>
         <wsse:UsernameToken>
            <wsse:Username>admin</wsse:Username>
            <wsse:Password>admin123</wsse:Password>
         </wsse:UsernameToken>
      </wsse:Security>
   </soapenv:Header>
   <soapenv:Body>
      <tns:uploadNationalIdRequest>
         <tns:loanId>1</tns:loanId>
         <tns:fileContent>U29tZSB0ZXh0IGZpbGUgZm9yIHRlc3RpbmcgTUxC</tns:fileContent>
         <tns:fileName>test.txt</tns:fileName>
      </tns:uploadNationalIdRequest>
   </soapenv:Body>
</soapenv:Envelope>

```

### 5. Get All Loans by National ID

Returns a list of all loans associated with a national ID.

**Request:**

```xml
<soapenv:Envelope xmlns:soapenv="[http://schemas.xmlsoap.org/soap/envelope/](http://schemas.xmlsoap.org/soap/envelope/)"
                  xmlns:tns="[http://www.example.com/bankloan/soap](http://www.example.com/bankloan/soap)"
                  xmlns:wsse="[http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd](http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd)">
   <soapenv:Header>
      <wsse:Security>
         <wsse:UsernameToken>
            <wsse:Username>admin</wsse:Username>
            <wsse:Password>admin123</wsse:Password>
         </wsse:UsernameToken>
      </wsse:Security>
   </soapenv:Header>
   <soapenv:Body>
      <tns:getAllLoansByNationalIdRequest>
         <tns:nationalId>1234567890</tns:nationalId>
      </tns:getAllLoansByNationalIdRequest>
   </soapenv:Body>
</soapenv:Envelope>

```

---

## 📝 Notes

* This project demonstrates **SOAP-based enterprise services**.
* It highlights common real-world SOAP challenges such as **MTOM**, **Security**, **Validation**, and **Error Handling**.

---

**Author:** Milad Rostami

```

```