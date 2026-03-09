
package com.deloitte.fms.Exceptions;
 
public class UserAlreadyExistsException  extends RuntimeException {
 
	private static final long serialVersionUID = 1L;
 
	public UserAlreadyExistsException(String message) {
		super(message);
	}
 
}