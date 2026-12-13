package com.municipal.redressal.dto;

	import jakarta.validation.constraints.NotBlank;
	import jakarta.validation.constraints.Size;
	import org.springframework.web.multipart.MultipartFile;

	public class StatusUpdateDTO {

	    @NotBlank(message = "Remarks are required")
	    @Size(max = 1000)
	    private String remarks;

	    private MultipartFile proofPhoto;

	    public String getRemarks() { return remarks; }
	    public void setRemarks(String remarks) { this.remarks = remarks; }
	    public MultipartFile getProofPhoto() { return proofPhoto; }
	    public void setProofPhoto(MultipartFile proofPhoto) { this.proofPhoto = proofPhoto; }
	}


