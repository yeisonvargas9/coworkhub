package com.coworkhub.coworkhub.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Plan de membresia. overageDiscount es un porcentaje entero (ej. 20 = 20%) que se descuenta a las horas excedentes (RN-07).
 */
@Entity
@Table(name = "membership_plans")
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer includedHoursPerMonth;

    @Column(nullable = false)
    private Integer overageDiscount;

    @Column(nullable = false)
    private Integer maxActiveBookings;

    @OneToMany(mappedBy = "membershipPlan")
    private List<Member> members = new ArrayList<>();

    /** JPA exige un constructor vacio. */
    public MembershipPlan() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getIncludedHoursPerMonth() {
        return includedHoursPerMonth;
    }

    public void setIncludedHoursPerMonth(Integer includedHoursPerMonth) {
        this.includedHoursPerMonth = includedHoursPerMonth;
    }

    public Integer getOverageDiscount() {
        return overageDiscount;
    }

    public void setOverageDiscount(Integer overageDiscount) {
        this.overageDiscount = overageDiscount;
    }

    public Integer getMaxActiveBookings() {
        return maxActiveBookings;
    }

    public void setMaxActiveBookings(Integer maxActiveBookings) {
        this.maxActiveBookings = maxActiveBookings;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members;
    }

}
