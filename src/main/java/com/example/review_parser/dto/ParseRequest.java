package com.example.review_parser.dto;

public class ParseRequest {
    private String url;

    public ParseRequest() {}
    public ParseRequest(String url) { this.url = url; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}