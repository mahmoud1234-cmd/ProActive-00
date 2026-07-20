package com.app.demo.repository;

import com.app.demo.entity.User;
import com.app.demo.entity.Enums.UserRole;
import com.app.demo.entity.Enums.UserStatus;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // ===== METHODES DE BASE =====
    
    // 1. Trouver un utilisateur par email (retourne un Optional)
    Optional<User> findByEmail(String email);
    
    // 3. Vérifier si un email existe déjà
    boolean existsByEmail(String email);
    
    // 4. Trouver un utilisateur par email et mot de passe (pour authentification)
    User findByEmailAndPassword(String email, String password);
    
    // ===== METHODES PAR STATUT =====
    
    // 5. Trouver les utilisateurs par statut
    List<User> findByStatus(UserStatus status);
    
    // 6. Trouver les utilisateurs par statut (triés par date de création)
    List<User> findByStatusOrderByCreatedAtDesc(UserStatus status);
    
    // 7. Compter les utilisateurs par statut
    long countByStatus(UserStatus status);
    
    // ===== METHODES PAR ROLE =====
    
    // 8. Trouver les utilisateurs par rôle
    List<User> findByRole(UserRole role);
    
    // 9. Trouver les utilisateurs par rôle et statut
    List<User> findByRoleAndStatus(UserRole role, UserStatus status);
    
    // 10. Compter les utilisateurs par rôle
    long countByRole(UserRole role);
    
    // ===== METHODES DE RECHERCHE =====
    
    // 11. Rechercher des utilisateurs par nom ou email (JPQL)
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<User> searchUsers(@Param("keyword") String keyword);
    
    // 12. Rechercher des utilisateurs par nom complet (JPQL)
    @Query("SELECT u FROM User u WHERE LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :fullName, '%'))")
    List<User> findByFullNameContaining(@Param("fullName") String fullName);
    
    // 13. Rechercher des utilisateurs par email (JPQL)
    @Query("SELECT u FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    List<User> findByEmailContaining(@Param("email") String email);
    
    // ===== METHODES AVEC TRI =====
    
    // 14. Récupérer tous les utilisateurs triés par nom
    List<User> findAllByOrderByLastNameAscFirstNameAsc();
    
    // 15. Récupérer les utilisateurs par statut triés par nom
    List<User> findByStatusOrderByLastNameAsc(UserStatus status);
    
    // 16. Récupérer les utilisateurs créés récemment
    List<User> findTop10ByOrderByCreatedAtDesc();
    
    // ===== METHODES DE VERIFICATION =====
    
    // 17. Vérifier si un email existe (retourne boolean)
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email")
    boolean checkIfEmailExists(@Param("email") String email);
    
    // 18. Vérifier si un utilisateur existe par ID et statut
    boolean existsByIdAndStatus(Long id, UserStatus status);
    
    // ===== METHODES AVEC DATE =====
    
    // 19. Trouver les utilisateurs créés après une date
    List<User> findByCreatedAtAfter(java.time.LocalDateTime date);
    
    // 20. Trouver les utilisateurs créés entre deux dates
    List<User> findByCreatedAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    
    // 21. Trouver les utilisateurs mis à jour récemment
    List<User> findByUpdatedAtAfter(java.time.LocalDateTime date);
    
    // ===== METHODES NATIVES (SQL) =====
    
    // 22. Trouver un utilisateur par email (requête native)
    @Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
    User findUserByEmailNative(@Param("email") String email);
    
    // 23. Compter les utilisateurs actifs (APPROVED)
    @Query(value = "SELECT COUNT(*) FROM users WHERE status = 'APPROVED'", nativeQuery = true)
    long countActiveUsers();
    
    // 24. Compter les utilisateurs par statut (requête native avec paramètre)
    @Query(value = "SELECT COUNT(*) FROM users WHERE status = :status", nativeQuery = true)
    long countUsersByStatusNative(@Param("status") String status);
    
    // ===== METHODES AVEC PROJECTION =====
    
    // 25. Récupérer seulement les emails des utilisateurs
    @Query("SELECT u.email FROM User u")
    List<String> findAllEmails();
    
    // 26. Récupérer les utilisateurs avec leurs noms complets
    @Query("SELECT u.id, u.firstName, u.lastName, u.email FROM User u")
    List<Object[]> findUsersBasicInfo();
    
    // 27. Récupérer les utilisateurs par rôle avec projection
    @Query("SELECT u.id, u.firstName, u.lastName, u.email FROM User u WHERE u.role = :role")
    List<Object[]> findUsersBasicInfoByRole(@Param("role") UserRole role);

    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);
}
