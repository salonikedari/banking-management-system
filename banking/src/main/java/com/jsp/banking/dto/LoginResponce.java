package com.jsp.banking.dto;

public class LoginResponce {
	 private String message;
	    private String token;

	    public LoginResponce(String message, String token) {
			
			this.message = message;
			this.token = token;
		}

		public String getMessage() {
	        return message;
	    }

	    public String getToken() {
	        return token;
	    }
}
