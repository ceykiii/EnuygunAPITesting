package com.enuygun.qa.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PetstoreApiResponse {
    private Integer code;
    private String type;
    private String message;

    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PetstoreApiResponse)) return false;
        PetstoreApiResponse r = (PetstoreApiResponse) o;
        return Objects.equals(code, r.code) && Objects.equals(message, r.message);
    }

    @Override public int hashCode() { return Objects.hash(code, type, message); }

    @Override
    public String toString() {
        return "PetstoreApiResponse{code=" + code + ", type='" + type + "', message='" + message + "'}";
    }
}
