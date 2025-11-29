package com.algonquincollege.cst8277.entity;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.algonquincollege.cst8277.rest.serializer.StudentClubSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("unused")

/**
 * The persistent class for the student_club database table.
 */
//TODO SC01 - Add the missing annotations.
@Entity(name = "StudentClub")
@Table(name = "student_club")
@Access(AccessType.FIELD)
@AttributeOverride(name = "id", column = @Column(name = "club_id"))
@NamedQuery(name = "StudentClub.findAll", query = "SELECT DISTINCT sc FROM StudentClub sc LEFT JOIN FETCH sc.studentMembers")
@NamedQuery(name = "StudentClub.findById", query = "SELECT DISTINCT sc FROM StudentClub sc LEFT JOIN FETCH sc.studentMembers WHERE sc.id = :param1")
//TODO SC02 - StudentClub has subclasses Academic and NonAcademic.  Look at lecture slides for InheritanceType.
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "academic", discriminatorType = DiscriminatorType.INTEGER, length = 1)
//TODO SC03 - Do we need a mapped super class?  If so, which one?
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME, 
    include = JsonTypeInfo.As.PROPERTY, 
    property = "entity-type",
    visible = true,
    defaultImpl = NonAcademic.class
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = Academic.class, name = "academic"),
    @JsonSubTypes.Type(value = NonAcademic.class, name = "non_academic")
})
public class StudentClub extends PojoBase implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public static final String ALL_STUDENT_CLUBS_QUERY = "StudentClub.findAll";
    public static final String SPECIFIC_STUDENT_CLUB_QUERY = "StudentClub.findById";

    // TODO SC04 - Add the missing annotations.
    @Basic(optional = false)
    @Column(name = "name", length = 100, nullable = false, unique = true)
    protected String name;

    // TODO SC05 - Add the missing annotations.
    @Column(name = "description", length = 100)
    protected String desc;

    // TODO SC06 - Add the missing annotations.
    @Column(name = "academic", insertable = false, updatable = false)
    protected boolean isAcademic;

    // TODO SC07 - Add the M:N annotation.  What should be the cascade and fetch types?
    @ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.LAZY, mappedBy = "studentClubs")
    // TODO SC08 - Add other missing annotations.
    @JsonSerialize(using = StudentClubSerializer.class)
    protected Set<Student> studentMembers = new HashSet<Student>();
    
    // TODO SC09 - Add the missing annotations.
    @Transient
    protected boolean editable = false;

    public StudentClub() {
        super();
    }

    public StudentClub(boolean isAcademic) {
        this();
        this.isAcademic = isAcademic;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
    
    public boolean getAcademic() {
        return this.isAcademic;
    }

    public void setAcademic(boolean isAcademic) {
        this.isAcademic = isAcademic;
    }

    // TODO SC10 - Is an annotation needed here?
    public Set<Student> getStudentMembers() {
        return studentMembers;
    }

    public void setStudentMembers(Set<Student> studentMembers) {
        this.studentMembers = studentMembers;
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("StudentClub[id = ").append(id).append(", name = ").append(name).append(", desc = ")
                .append(desc).append(", isAcademic = ").append(isAcademic)
                .append(", created = ").append(created).append(", updated = ").append(updated).append(", version = ").append(version).append("]");
        return builder.toString();
    }
    
}