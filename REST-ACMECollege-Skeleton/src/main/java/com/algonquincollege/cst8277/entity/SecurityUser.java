package com.algonquincollege.cst8277.entity;

import java.io.Serializable;
import java.security.Principal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.algonquincollege.cst8277.rest.serializer.SecurityRoleSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

//TODO SU01 - Make this into JPA entity and add all the necessary annotations inside the class.
@Entity(name = "SecurityUser")
@Table(name = "security_user")
@NamedQuery(name = "SecurityUser.userByName", query = "SELECT su FROM SecurityUser su LEFT JOIN FETCH su.roles LEFT JOIN FETCH su.student WHERE su.username = :param1")
@NamedQuery(name = "SecurityUser.userByStudentId", query = "SELECT su FROM SecurityUser su LEFT JOIN FETCH su.roles LEFT JOIN FETCH su.student WHERE su.student.id = :param1")
public class SecurityUser implements Serializable, Principal {
  /** Explicit set serialVersionUID */
  private static final long serialVersionUID = 1L;
  
  public static final String SECURITY_USER_BY_NAME = "SecurityUser.userByName";
  public static final String SECURITY_USER_BY_STUDENT_ID = "SecurityUser.userByStudentId";

  //TODO SU02 - Add annotations.
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "user_id")
  protected int id;
  
  //TODO SU03 - Add annotations.
  @Basic(optional = false)
  @Column(name = "username", length = 100, nullable = false, unique = true)
  protected String username;
  
  //TODO SU04 - Add annotations.
  @Basic(optional = false)
  @Column(name = "password_hash", length = 256, nullable = false)
  protected String pwHash;
  
  //TODO SU05 - Add annotations.
  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "student_id", referencedColumnName = "id")
  protected Student student;
  
  //TODO SU06 - Add annotations.
  @ManyToMany(cascade = CascadeType.MERGE, fetch = FetchType.EAGER)
  @JoinTable(name = "user_has_role",
      joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "role_id"))
  protected Set<SecurityRole> roles = new HashSet<SecurityRole>();

  public SecurityUser() {
      super();
  }

  public int getId() {
      return id;
  }
  
  public void setId(int id) {
      this.id = id;
  }

  public String getUsername() {
      return username;
  }
  
  public void setUsername(String username) {
      this.username = username;
  }

  public String getPwHash() {
      return pwHash;
  }
  
  public void setPwHash(String pwHash) {
      this.pwHash = pwHash;
  }

  // TODO SU07 - Setup to use custom JSON serializer called SecurityRoleSerializer
  @JsonSerialize(using = SecurityRoleSerializer.class)
  public Set<SecurityRole> getRoles() {
      return roles;
  }
  
  public void setRoles(Set<SecurityRole> roles) {
      this.roles = roles;
  }

  public Student getStudent() {
      return student;
  }
  
  public void setStudent(Student student) {
      this.student = student;
  }

  // Principal
  @Override
  public String getName() {
      return getUsername();
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = super.hashCode();
      return prime * result + Objects.hash(getId());
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj) {
          return true;
      }
      if (obj == null) {
          return false;
      }
      if (obj instanceof SecurityUser otherSecurityUser) {
          return Objects.equals(this.getId(), otherSecurityUser.getId());
      }
      return false;
  }

  @Override
  public String toString() {
      StringBuilder builder = new StringBuilder();
      builder.append("SecurityUser [id = ").append(id).append(", username = ").append(username).append("]");
      return builder.toString();
  }
  
}