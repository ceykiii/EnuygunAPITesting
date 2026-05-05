package com.enuygun.qa.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Tag {
    private Long id;
    private String name;

    public Tag() {}

    public Tag(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag)) return false;
        Tag t = (Tag) o;
        return Objects.equals(id, t.id) && Objects.equals(name, t.name);
    }

    @Override public int hashCode() { return Objects.hash(id, name); }

    @Override public String toString() { return "Tag{id=" + id + ", name='" + name + "'}"; }
}
