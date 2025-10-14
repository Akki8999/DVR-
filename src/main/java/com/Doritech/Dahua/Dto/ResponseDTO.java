package com.Doritech.Dahua.Dto;

import lombok.Data;

import java.util.List;

/**
 * 
 * @author B0222963
 *
 * @param <T>
 */

@Data
public class ResponseDTO<T> {

	private List<ApiMessage> messages;

	private List<T> details;

	private boolean isValid;

	public ResponseDTO(List<T> details, List<ApiMessage> messages, boolean isValid) {
		this.setDetails(details);
		this.messages = messages;
		this.isValid = isValid;

	}

	public ResponseDTO() {
	}


	public void setMessages(List<ApiMessage> messages) {
		this.messages = messages;
	}

	public List<T> getDetails() {
		return details;
	}

	public void setDetails(List<T> details) {
		this.details = details;
	}

	public boolean isValid() {
		return isValid;
	}

	public void setValid(boolean isValid) {
		this.isValid = isValid;
	}

}