# Résumé des concepts Spring Boot (cours + TP)

## Projet et configuration
- Spring Initializr, Maven (`pom.xml`) ou Gradle, `spring-boot-starter-parent`.
- Starters : `web`, `data-jpa`, `security`, `validation`, `thymeleaf`, `mail`, `jdbc`, `data-rest` ; driver MySQL.
- `application.properties` (ou `.yml`) : `server.port`, `spring.datasource.*`, `spring.jpa.show-sql`, `spring.jpa.hibernate.ddl-auto` ; `@Value("${...}")`.

## Couches
Client → **Controller** → **Service** → **Repository** → base (entités = Model), reliées par injection de dépendances (`@Autowired`).

## Persistance (JPA / Hibernate)
- Notions : JDBC (et ses limites), ORM, JPA = spécification, Hibernate = implémentation.
- Entités : `@Entity`, `@Table` (`@UniqueConstraint`), `@Id`, `@GeneratedValue` (AUTO, IDENTITY, SEQUENCE, TABLE), `@Column`, `@Transient`, `@Temporal`, `@Enumerated(EnumType.STRING)`.
- Héritage : `@Inheritance` (SINGLE_TABLE, TABLE_PER_CLASS, JOINED), `@DiscriminatorColumn`, `@DiscriminatorValue`.
- Associations : `@OneToOne`, `@OneToMany(mappedBy, cascade)`, `@ManyToOne`, `@ManyToMany`, `@JoinColumn`, `@JoinTable`, `FetchType.LAZY`.
- Repository : `@Repository`, `extends JpaRepository<Entité, Id>`, méthodes dérivées (`findByTitre`, `existsByEmail`), `Optional`.
- Service : `@Service`, CRUD (`save`, `findAll`, `findById`, `saveAndFlush`, `deleteById`).

## Contrôleurs
- MVC : `@Controller`, `Model`, `@ModelAttribute`, `BindingResult`, pages Thymeleaf, `redirect:`.
- REST : `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@RequestBody`, `@PathVariable`.
- Réponses : `ResponseEntity`, `HttpStatus` (OK, CREATED, NO_CONTENT, NOT_FOUND, 500), `try/catch`.
- Tests avec Postman.

## Validation
`@Valid`, `@NotBlank`, `@Size`, `@Email` ; classes `LoginRequest`, `SignupRequest`, `JwtResponse`, `MessageResponse`.

## Lombok
`@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@RequiredArgsConstructor`, `@ToString`, `@EqualsAndHashCode`, `@Data` (déconseillé sur les entités liées), `@FieldDefaults`.

## Sécurité (Spring Security + JWT)
- Stateful (session) / stateless (jeton), CSRF, JWT = header.payload.signature.
- `User`, `Role`, enum `ERole` ; `UserDetails`, `UserDetailsService`.
- `JwtUtils` (`@Component`), filtre `OncePerRequestFilter`, `AuthenticationEntryPoint` (401).
- `@Configuration`, `@Bean` : `SecurityFilterChain`, `AuthenticationManager`, `DaoAuthenticationProvider`, `BCryptPasswordEncoder` ; sessions STATELESS, CSRF désactivé, `permitAll` / `authenticated`, sécurité par méthode (`@EnableGlobalMethodSecurity`).
- `AuthController` : `/signup`, `/signin` ; `RefreshToken` (entité, repository, service).

## Déjà utilisé dans le projet, mais absent des cours
À savoir expliquer à la soutenance :
- Injection par constructeur (au lieu de `@Autowired`).
- DTO en `record` pour les requêtes et réponses.
- `@Transactional`, `@Version` (modifications simultanées), `@Query`.
- `@RestControllerAdvice` + `@ExceptionHandler` (erreurs centralisées).
- `@PreAuthorize`, `@AuthenticationPrincipal`, `@EnableMethodSecurity`.

Lombok est vu en cours mais n'est **pas** utilisé dans le projet.
