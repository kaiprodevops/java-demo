/********************************************************************************************************
 * File:  StudentClub.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * */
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

// Necessary imports for the Requirement 4c (Custom Serializer)
import com.algonquincollege.cst8277.rest.serializer.StudentClubSerializer;
import com.algonquincollege.cst8277.rest.serializer.StudentClubDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@SuppressWarnings("unused")

/**
 * The persistent class for the student_club database table.
 */
@Entity(name = "StudentClub")
@Table(name = "student_club")
@Access(AccessType.FIELD)
@AttributeOverride(name = "id", column = @Column(name = "club_id"))
// Requirement: Use DISTINCT and LEFT JOIN FETCH for Fetch Strategy
@NamedQuery(name = "StudentClub.findAll", query = "SELECT DISTINCT sc FROM StudentClub sc LEFT JOIN FETCH sc.studentMembers")
@NamedQuery(name = "StudentClub.findById", query = "SELECT DISTINCT sc FROM StudentClub sc LEFT JOIN FETCH sc.studentMembers WHERE sc.id = :param1")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "academic", discriminatorType = DiscriminatorType.INTEGER, length = 1)
// FIX: Add Jackson annotations to handle JSON polymorphism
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
    // Constant needed by Service layer
    public static final String SPECIFIC_STUDENT_CLUB_QUERY = "StudentClub.findById";

	@Basic(optional = false)
	@Column(name = "name", length = 100, nullable = false, unique = true)
	protected String name;

	@Column(name = "description", length = 100)
	protected String desc;

	@Column(name = "academic", insertable = false, updatable = false)
	protected boolean isAcademic;

    // Requirement: Use Serializer to show count (removed @JsonIgnore)
	@ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.LAZY, mappedBy = "studentClubs")
    @JsonSerialize(using = StudentClubSerializer.class)
    @JsonDeserialize(using = StudentClubDeserializer.class)
	protected Set<Student> studentMembers = new HashSet<Student>();
	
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

    // Requirement: Removed @JsonIgnore on getter as well, let Serializer handle it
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