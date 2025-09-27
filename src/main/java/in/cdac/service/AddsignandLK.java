package in.cdac.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import in.cdac.dto.Dto;
import in.cdac.util.HMACUtil;

@Service
public class AddsignandLK {
	@Autowired
    private Dto dto;
	 private final ObjectMapper objectMapper = new ObjectMapper();
	 public String addSignatureAndLK( String requestJson) throws Exception {
		   JsonNode requestNode = objectMapper.readTree(requestJson);

	        ObjectNode header = (ObjectNode) requestNode.get("header");
	        ObjectNode msg = (ObjectNode) requestNode.get("msg");
	        
	        String ac = header.get("ac").asText();
	   	 List<String> subauacodelk = dto.getSaAndLicenseKey(ac);
	   	 String lk=subauacodelk.get(1);
	        // Add license key
	        header.put("lk", lk);

	        // Generate signature (example HMAC of header + msg.data)
	        String headerJson = objectMapper.writeValueAsString(header);
	        String message =objectMapper.writeValueAsString(msg); 
	        String signature = HMACUtil.generateHMAC(headerJson, message);

	        // Set signature
	        ObjectNode finalRequest = objectMapper.createObjectNode();
	        finalRequest.put("signature", signature); // first
	        finalRequest.set("header", header);       // then header
	        finalRequest.set("msg", msg);   
	        System.out.println("Final JSON with signature and lk:\n" +
	                            objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(finalRequest));

	        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(finalRequest);
	    }
}
