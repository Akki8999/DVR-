package com.Doritech.Dahua.Dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class ApiMessage {

    // Setter for the message property
    private String message;


	public ApiMessage(String message) {
		this.message = message;
	}




}