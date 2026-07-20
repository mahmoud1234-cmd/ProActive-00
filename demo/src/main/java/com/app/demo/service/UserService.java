package com.app.demo.service;

import com.app.demo.entity.User;
import com.app.demo.entity.Enums.UserRole;
import com.app.demo.entity.Enums.UserStatus;
import com.app.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // ============================================================
    // ===== METHODES DE BASE =====
    // ============================================================
    
    /**
     * 1. Créer un utilisateur
     * Génère automatiquement le username si non fourni
     */
    public User createUser(User user) {
        // Vérifier si l'email existe déjà
        User existingUser = userRepository.findByEmail(user.getEmail()).orElse(null);
        if (existingUser != null) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }
        
        // ⭐ GÉNÉRER LE USERNAME SI NULL OU VIDE
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            // Générer à partir de l'email (avant le @)
            String baseUsername = user.getEmail().split("@")[0];
            
            // Vérifier si le username existe déjà
            String username = baseUsername;
            int counter = 1;
            while (userRepository.existsByUsername(username)) {
                username = baseUsername + counter;
                counter++;
            }
            user.setUsername(username);
        }
        
        // Encoder le mot de passe
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Définir les valeurs par défaut
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.PENDING);
        }
        if (user.getRole() == null) {
            user.setRole(UserRole.USER);
        }
        
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    /**
     * 2. Récupérer tous les utilisateurs
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * 3. Récupérer un utilisateur par ID
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
    }
    
    /**
     * 4. Récupérer un utilisateur par email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
    }
    
    /**
     * 5. Mettre à jour un utilisateur
     */
    public User updateUser(Long id, User userDetails) {
        User existingUser = getUserById(id);
        
        // Mettre à jour les champs
        if (userDetails.getUsername() != null && !userDetails.getUsername().isEmpty()) {
            // Vérifier si le username n'est pas déjà utilisé par un autre utilisateur
            if (userRepository.existsByUsername(userDetails.getUsername()) && 
                !userRepository.findByUsername(userDetails.getUsername()).orElse(null).getId().equals(id)) {
                throw new RuntimeException("Ce nom d'utilisateur est déjà utilisé");
            }
            existingUser.setUsername(userDetails.getUsername());
        }
        
        if (userDetails.getFirstName() != null) {
            existingUser.setFirstName(userDetails.getFirstName());
        }
        if (userDetails.getLastName() != null) {
            existingUser.setLastName(userDetails.getLastName());
        }
        if (userDetails.getEmail() != null) {
            // Vérifier si le nouvel email n'est pas déjà utilisé par un autre utilisateur
            User userWithEmail = userRepository.findByEmail(userDetails.getEmail()).orElse(null);
            if (userWithEmail != null && !userWithEmail.getId().equals(id)) {
                throw new RuntimeException("Cet email est déjà utilisé par un autre utilisateur");
            }
            existingUser.setEmail(userDetails.getEmail());
        }
        if (userDetails.getRole() != null) {
            existingUser.setRole(userDetails.getRole());
        }
        if (userDetails.getStatus() != null) {
            existingUser.setStatus(userDetails.getStatus());
        }
        
        existingUser.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(existingUser);
    }
    
    /**
     * 6. Supprimer un utilisateur
     */
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
    
    /**
     * 7. Mettre à jour le mot de passe
     */
    public User updatePassword(Long id, String oldPassword, String newPassword) {
        User user = getUserById(id);
        
        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Ancien mot de passe incorrect");
        }
        
        // Encoder le nouveau mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    // ============================================================
    // ===== METHODES DE GESTION DES STATUTS =====
    // ============================================================
    
    /**
     * 8. Approuver un utilisateur
     */
    public User approveUser(Long id) {
        User user = getUserById(id);
        user.setStatus(UserStatus.APPROVED);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    /**
     * 9. Rejeter un utilisateur
     */
    public User rejectUser(Long id) {
        User user = getUserById(id);
        user.setStatus(UserStatus.REJECTED);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    /**
     * 10. Bannir un utilisateur
     */
    public User banUser(Long id) {
        User user = getUserById(id);
        user.setStatus(UserStatus.BANNED);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    /**
     * 11. Activer un utilisateur (passer de BANNED ou REJECTED à PENDING)
     */
    public User activateUser(Long id) {
        User user = getUserById(id);
        user.setStatus(UserStatus.PENDING);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    // ============================================================
    // ===== METHODES DE RECHERCHE =====
    // ============================================================
    
    /**
     * 12. Récupérer les utilisateurs par statut
     */
    public List<User> getUsersByStatus(UserStatus status) {
        return userRepository.findByStatus(status);
    }
    
    /**
     * 13. Récupérer les utilisateurs par rôle
     */
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * 14. Récupérer les utilisateurs approuvés
     */
    public List<User> getApprovedUsers() {
        return userRepository.findByStatus(UserStatus.APPROVED);
    }
    
    /**
     * 15. Récupérer les utilisateurs en attente
     */
    public List<User> getPendingUsers() {
        return userRepository.findByStatus(UserStatus.PENDING);
    }
    
    /**
     * 16. Récupérer les utilisateurs bannis
     */
    public List<User> getBannedUsers() {
        return userRepository.findByStatus(UserStatus.BANNED);
    }
    
    /**
     * 17. Récupérer les utilisateurs rejetés
     */
    public List<User> getRejectedUsers() {
        return userRepository.findByStatus(UserStatus.REJECTED);
    }
    
    /**
     * 18. Vérifier si un email existe
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * 19. Vérifier si un username existe
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    /**
     * 20. Rechercher des utilisateurs par mot-clé (nom, prénom, email)
     */
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllUsers();
        }
        return userRepository.searchUsers(keyword.trim());
    }
    
    /**
     * 21. Rechercher des utilisateurs par nom complet
     */
    public List<User> searchByFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return getAllUsers();
        }
        return userRepository.findByFullNameContaining(fullName.trim());
    }

    // ============================================================
    // ===== METHODES D'AUTHENTIFICATION =====
    // ============================================================
    
    /**
     * 22. Authentifier un utilisateur (pour login)
     */
    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
        
        // Vérifier si l'utilisateur est approuvé
        if (user.getStatus() != UserStatus.APPROVED) {
            throw new RuntimeException("Compte non approuvé. Veuillez contacter l'administrateur.");
        }
        
        // Vérifier le mot de passe
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
        
        return user;
    }
    
    /**
     * 23. Changer le rôle d'un utilisateur
     */
    public User changeUserRole(Long id, UserRole newRole) {
        User user = getUserById(id);
        user.setRole(newRole);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    // ============================================================
    // ===== METHODES STATISTIQUES =====
    // ============================================================
    
    /**
     * 24. Récupérer le nombre total d'utilisateurs
     */
    public long getTotalUsers() {
        return userRepository.count();
    }
    
    /**
     * 25. Récupérer le nombre d'utilisateurs par statut
     */
    public long countUsersByStatus(UserStatus status) {
        return userRepository.countByStatus(status);
    }
    
    /**
     * 26. Récupérer le nombre d'utilisateurs par rôle
     */
    public long countUsersByRole(UserRole role) {
        return userRepository.countByRole(role);
    }
    
    /**
     * 27. Récupérer les statistiques complètes des utilisateurs
     */
    public UserStats getUserStats() {
        UserStats stats = new UserStats();
        stats.setTotalUsers(getTotalUsers());
        stats.setTotalApproved(countUsersByStatus(UserStatus.APPROVED));
        stats.setTotalPending(countUsersByStatus(UserStatus.PENDING));
        stats.setTotalBanned(countUsersByStatus(UserStatus.BANNED));
        stats.setTotalRejected(countUsersByStatus(UserStatus.REJECTED));
        stats.setTotalAdmins(countUsersByRole(UserRole.ADMIN));
        stats.setTotalManagers(countUsersByRole(UserRole.MANAGER));
        stats.setTotalUsersRole(countUsersByRole(UserRole.USER));
        return stats;
    }

    // ============================================================
    // ===== CLASSE STATS INTERNE =====
    // ============================================================
    
    public static class UserStats {
        private long totalUsers;
        private long totalApproved;
        private long totalPending;
        private long totalBanned;
        private long totalRejected;
        private long totalAdmins;
        private long totalManagers;
        private long totalUsersRole;

        // Getters et Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getTotalApproved() { return totalApproved; }
        public void setTotalApproved(long totalApproved) { this.totalApproved = totalApproved; }
        
        public long getTotalPending() { return totalPending; }
        public void setTotalPending(long totalPending) { this.totalPending = totalPending; }
        
        public long getTotalBanned() { return totalBanned; }
        public void setTotalBanned(long totalBanned) { this.totalBanned = totalBanned; }
        
        public long getTotalRejected() { return totalRejected; }
        public void setTotalRejected(long totalRejected) { this.totalRejected = totalRejected; }
        
        public long getTotalAdmins() { return totalAdmins; }
        public void setTotalAdmins(long totalAdmins) { this.totalAdmins = totalAdmins; }
        
        public long getTotalManagers() { return totalManagers; }
        public void setTotalManagers(long totalManagers) { this.totalManagers = totalManagers; }
        
        public long getTotalUsersRole() { return totalUsersRole; }
        public void setTotalUsersRole(long totalUsersRole) { this.totalUsersRole = totalUsersRole; }
    }
}