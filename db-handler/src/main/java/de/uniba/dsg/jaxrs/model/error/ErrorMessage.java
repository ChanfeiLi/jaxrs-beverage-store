package de.uniba.dsg.jaxrs.model.error;

import jakarta.xml.bind.annotation.XmlRootElement; //  for JAXB compatibility

@XmlRootElement // Annotation for XML serialization if needed
public class ErrorMessage {
    private String message;
    private ErrorType type;

    public ErrorMessage() {
        // Default constructor for Jackson/JAXB
    }

    public ErrorMessage(ErrorType type, String message) {
        this.type = type;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ErrorType getType() {
        return type;
    }

    public void setType(ErrorType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "ErrorMessage{" +
                "errorType=" + this.type +
                ", message='" + this.message + '\'' +
                '}';
    }
}