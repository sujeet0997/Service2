package in.cdac.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import in.cdac.service.*;
import in.cdac.util.SimpleFileLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api")
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private AddsignandLK addsignandLK;

    @Autowired
    private storedata sdata;

    @Autowired
    private SimpleFileLogger simpleFileLogger;
    
    @Autowired
    ApiService apiservice;

    @PostMapping("/process1")
    public ResponseEntity<?> processMessage(@RequestBody String param1) throws Exception {
        logger.info("Incoming /process1 request: {}", param1);
        simpleFileLogger.logRequest("Incoming /process1 request:  "+param1);

        String encryptedRequest = addsignandLK.addSignatureAndLK(param1);

        logger.info("Response from /process1: {}", encryptedRequest);
        simpleFileLogger.logResponse("Response from /process1:  "+encryptedRequest);
        return ResponseEntity.ok(encryptedRequest);
    }

    @PostMapping("/processEndpoint")
    public ResponseEntity<?> processEnding(@RequestBody String param1) throws Exception {
        logger.info("Incoming /processEndpoint request: {}", param1);
        simpleFileLogger.logRequest("Incoming /processEndpoint request: {}"+param1);

        sdata.storagedata(param1);

        String encryptedRequest = "I am Endpoint";
        logger.info("Response from /processEndpoint: {}", encryptedRequest);
        simpleFileLogger.logResponse(encryptedRequest);

        return ResponseEntity.ok(encryptedRequest);
    }
    
   @PostMapping("/subcription")
   public ResponseEntity<?> processsubscription(@RequestBody String Params) throws Exception
   {
	   logger.info("Incoming /subcription request: {}", Params);
       simpleFileLogger.logRequest("Incoming /processEndpoint request: {}"+Params);

	   String encryptedresponse= addsignandLK.addSignatureAndLK(Params);
	   String subscriptionresponse=apiservice.sendData(encryptedresponse);
	   logger.info("Response from /subcription: {}", subscriptionresponse);
	   System.out.println(subscriptionresponse);
       simpleFileLogger.logResponse(subscriptionresponse);
	   return ResponseEntity.ok(subscriptionresponse);
	   
   }
}
