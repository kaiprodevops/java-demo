package com.algonquincollege.cst8277.rest.serializer;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import com.algonquincollege.cst8277.entity.Student;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

public class StudentClubDeserializer extends StdDeserializer<Set<Student>> {
    private static final long serialVersionUID = 1L;

    public StudentClubDeserializer() {
        this(null);
    }

    public StudentClubDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public Set<Student> deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        Set<Student> students = new HashSet<>();
        
        // Check if it's an array
        if (jp.currentToken() == JsonToken.START_ARRAY) {
            while (jp.nextToken() != JsonToken.END_ARRAY) {
                if (jp.currentToken() == JsonToken.START_OBJECT) {
                    Student student = new Student();
                    while (jp.nextToken() != JsonToken.END_OBJECT) {
                        String fieldName = jp.currentName();
                        jp.nextToken();
                        
                        if ("id".equals(fieldName)) {
                            student.setId(jp.getIntValue());
                        } else if ("firstName".equals(fieldName)) {
                            student.setFirstName(jp.getText());
                        } else if ("lastName".equals(fieldName)) {
                            student.setLastName(jp.getText());
                        }
                    }
                    students.add(student);
                }
            }
        }
        
        return students;
    }
}
