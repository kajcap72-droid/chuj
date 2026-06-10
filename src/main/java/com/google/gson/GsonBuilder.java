package com.google.gson;

public class GsonBuilder {
    public GsonBuilder setDateFormat(String pattern) { return this; }
    public Gson create() { return new Gson(); }
}
