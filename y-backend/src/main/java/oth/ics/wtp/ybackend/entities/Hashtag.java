//package oth.ics.wtp.ybackend.entities;
//
//import jakarta.persistence.*;
//import lombok.*;
//import java.util.*;
//
//@Entity
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Hashtag {
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
//
//    @Column(unique = true, nullable = false)
//    private String tag;
//
//    @ManyToMany(mappedBy = "hashtags")
//    private Set<Post> tweets = new HashSet<>();
//}
