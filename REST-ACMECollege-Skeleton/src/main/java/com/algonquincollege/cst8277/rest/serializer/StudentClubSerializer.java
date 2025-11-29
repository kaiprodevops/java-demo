package com.algonquincollege.cst8277.rest.serializer;

import java.io.IOException;
import java.util.Set;

import com.algonquincollege.cst8277.entity.Student;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class StudentClubSerializer extends StdSerializer<Set<Student>> {
    private static final long serialVersionUID = 1L;

    public StudentClubSerializer() {
        this(null);
    }

    public StudentClubSerializer(Class<Set<Student>> t) {
        super(t);
    }

    @Override
    public void serialize(Set<Student> students, JsonGenerator gen, SerializerProvider provider) throws IOException {
        // Serialize as an array of student IDs instead of just a count
        gen.writeStartArray();
        if (students != null) {
            for (Student student : students) {
                gen.writeStartObject();
                gen.writeNumberField("id", student.getId());
                gen.writeStringField("firstName", student.getFirstName());
                gen.writeStringField("lastName", student.getLastName());
                gen.writeEndObject();
            }
        }
        gen.writeEndArray();
    }
}