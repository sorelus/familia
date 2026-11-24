# 🏗️ PLAN D'ARCHITECTURE - APPLICATION FAMILIA

## 📋 RÔLE ET OBJECTIF
Système de développement collaboratif structuré en **4 rôles** (**SUPERVISEUR**, **ARCHITECTE**, **TECH LEAD**, **DEV**) pour construire une application web **monolithique** complète en **Java + Spring Boot 4.x (Maven) + Thymeleaf**, connectée à **MySQL (via Docker)**.

---

## 📊 ANALYSE DES ÉCARTS PAR RAPPORT AUX SPÉCIFICATIONS

### ✅ CE QUI EST DÉJÀ EN PLACE (Bonne base)
1. **Modèle de données JPA** - Structure de base existante
2. **Spring Boot + Maven** - Configuration correcte
3. **MySQL en Docker** - docker-compose.yml prêt
4. **Sécurité Spring Security** - Authentification de base
5. **Templates Thymeleaf** - Quelques templates existants
6. **Fichiers i18n JSON** - Fichiers fr.json et en.json présents

### ❌ CE QUI MANQUE OU EST INCOMPLET

#### 1. **Modèle de données JPA/MySQL** ⚠️
- ✅ Person, Marriage, FamilyLink existants
- ❌ **Manque le champ `rootNodeId` dans les rôles pour lier CORDO/VIEWER à un nœud spécifique**
- ❌ **Manque la gestion des mots de passe par défaut + champ `mustChangePassword`**
- ❌ **Manque l'anti-boucle dans l'algorithme de sous-arborescence**

#### 2. **Architecture Sécurité** ⚠️
- ✅ Rôles ADMIN, CORDO, VIEWER existants
- ❌ **Pas de vérification côté serveur du périmètre `rootNodeId` (IDOR)**
- ❌ **Pas de gestion des mots de passe par défaut + changement obligatoire à 1re connexion**
- ❌ **Pas de réinitialisation de mot de passe sécurisée**

#### 3. **Internationalisation** ⚠️
- ✅ Fichiers fr.json et en.json existants
- ❌ **Manque le sélecteur de langue dans l'interface UI**
- ❌ **Messages incomplets pour les formulaires, erreurs, validation**

#### 4. **Graphe cliquable progressif** ⚠️
- ✅ Base de GraphService existante
- ❌ **Algorithme de sous-arborescence avec anti-boucle manquant**
- ❌ **Logique de dépliement progressif non implémentée**

#### 5. **Règles de suppression** ⚠️
- ❌ **Pas de validation "interdit de supprimer un nœud lié"**
- ❌ **Pas de logique "suppression lien mère-enfant supprime l'enfant"**

---

## 🏗️ PROPOSITION D'ARCHITECTURE (Rôle ARCHITECTE)

### 1. **Arborescence Maven et Templates Thymeleaf**

```
src/main/java/com/familytree/
├── config/                    # Configurations Spring
│   ├── SecurityConfig.java    ✅ Existe - à modifier
│   └── DataInitializer.java   ✅ Existe - à modifier
│
├── model/                     # Entités JPA
│   ├── Person.java            ⚠️ Ajouter mustChangePassword, rootNodeId
│   ├── Marriage.java          ✅ OK
│   ├── FamilyLink.java        ✅ OK
│   ├── User.java              ⚠️ Ajouter mustChangePassword
│   ├── Role.java              ⚠️ Ajouter rootNodeId
│   └── UserPermission.java    ✅ OK
│
├── repository/                # JPA Repositories
│   ├── PersonRepository.java  ⚠️ Ajouter méthodes de validation liens
│   ├── MarriageRepository.java ✅ OK
│   ├── FamilyLinkRepository.java ✅ OK
│   ├── UserRepository.java    ✅ OK
│   └── RoleRepository.java    ✅ OK
│
├── service/                   # Logique métier
│   ├── GraphService.java      ⚠️ Ajouter anti-boucle, dépliement progressif
│   ├── UserService.java       ⚠️ Ajouter gestion mots de passe
│   ├── AuthorizationService.java ⚠️ Ajouter vérification périmètre côté serveur
│   ├── DeletionService.java   ✅ Existe - à modifier pour règles de suppression
│   └── PasswordResetService.java  ❌ À créer
│
├── controller/                # Contrôleurs MVC
│   ├── HomeController.java    ✅ OK
│   ├── GraphController.java   ⚠️ Ajouter endpoints AJAX dépliement
│   ├── AdminController.java   ⚠️ Ajouter gestion complète admin
│   ├── AdminUserController.java ⚠️ Ajouter création/gestion utilisateurs
│   ├── LoginController.java   ✅ OK
│   └── DeletionController.java ✅ Existe - à modifier
│
├── dto/                       ❌ À créer - objets de transfert
│   ├── PersonDTO.java
│   ├── MarriageDTO.java
│   └── UserDTO.java
│
└── exception/                 ❌ À créer - gestion d'exceptions
    └── BusinessException.java

src/main/resources/
├── application.yml            ⚠️ Ajouter config mots de passe admin
├── templates/
│   ├── index.html            ✅ Existe
│   ├── login.html            ✅ Existe
│   ├── graph.html            ⚠️ Modifier pour graphe cliquable
│   ├── graph-person-detail.html ⚠️ Modifier pour détails progressifs
│   └── admin/                 ❌ À créer - dashboard, gestion utilisateurs
│       ├── dashboard.html
│       ├── persons.html
│       ├── marriages.html
│       ├── family-links.html
│       └── users.html
├── static/                    ❌ À créer - CSS, JS
│   ├── css/
│   │   └── style.css
│   └── js/
│       └── graph.js           ⚠️ Logique graphe D3.js cliquable
└── i18n/                      ✅ OK - fr.json, en.json existants

src/test/java/                ❌ À créer - tests unitaires et intégration
```

### 2. **Modèle de données JPA/MySQL + Règles**

#### Tables à modifier/créer :

```sql
-- Person (ajouter mustChangePassword)
CREATE TABLE persons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birth_date DATE,
    residence VARCHAR(255),
    gender ENUM('HOMME', 'FEMME') NOT NULL,
    must_change_password BOOLEAN DEFAULT FALSE,  -- ❌ À ajouter
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Marriage (existant)
CREATE TABLE marriages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    person_id BIGINT NOT NULL,
    spouse_id BIGINT NOT NULL,
    marriage_date DATE,
    FOREIGN KEY (person_id) REFERENCES persons(id),
    FOREIGN KEY (spouse_id) REFERENCES persons(id)
);

-- FamilyLink (existant - OK)
CREATE TABLE family_links (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mother_id BIGINT NOT NULL,
    child_id BIGINT NOT NULL,
    FOREIGN KEY (mother_id) REFERENCES persons(id),
    FOREIGN KEY (child_id) REFERENCES persons(id)
);

-- Role (ajouter rootNodeId pour CORDO/VIEWER)
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    root_node_id BIGINT NULL,  -- ❌ À ajouter - null pour ADMIN
    FOREIGN KEY (root_node_id) REFERENCES persons(id)
);

-- User (ajouter mustChangePassword)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    must_change_password BOOLEAN DEFAULT FALSE,  -- ❌ À ajouter
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- UserRoles (existant - OK)
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- UserPermission (existant - OK)
CREATE TABLE user_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    root_node_id BIGINT NOT NULL,
    permission_type ENUM('CORDO', 'VIEWER') NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_user_permission (user_id, permission_type)
);
```

#### Algorithme de sous-arborescence avec anti-boucle :

```java
/**
 * Récupère la sous-arborescence à partir d'un nœud racine
 * Implémente l'anti-boucle en vérifiant qu'on ne revient pas sur un ancêtre
 */
public Map<String, Object> getSubtreeWithCycleDetection(Long rootNodeId) {
    Set<Long> visitedNodes = new HashSet<>();  // Pour éviter les boucles
    return buildTreeRecursive(rootNodeId, visitedNodes);
}

private Map<String, Object> buildTreeRecursive(Long nodeId, Set<Long> visitedNodes) {
    if (visitedNodes.contains(nodeId)) {
        throw new BusinessException("Cycle détecté dans l'arborescence");
    }
    
    visitedNodes.add(nodeId);
    Person person = personRepository.findById(nodeId).orElse(null);
    
    Map<String, Object> nodeData = buildNodeData(person);
    
    // Récupérer les enfants via FamilyLink (mère-enfant uniquement)
    List<Person> children = getChildrenOfPerson(nodeId);
    
    if (!children.isEmpty()) {
        nodeData.put("children", new ArrayList<>());
        for (Person child : children) {
            Map<String, Object> childNode = buildTreeRecursive(child.getId(), visitedNodes);
            ((List<Map<String, Object>>)nodeData.get("children")).add(childNode);
        }
    }
    
    return nodeData;
}
```

### 3. **Architecture Sécurité**

#### Cycle de vie des mots de passe :

```java
@Entity
public class User {
    // ... autres champs
    
    @Column(name = "must_change_password")
    private Boolean mustChangePassword = false;
    
    public void forcePasswordChange() {
        this.mustChangePassword = true;
    }
}
```

#### Vérification côté serveur du périmètre (anti-IDOR) :

```java
@Service
public class AuthorizationService {
    
    /**
     * Vérifie que l'utilisateur a le droit d'accéder à ce nœud spécifique
     * Vérification systématique côté serveur pour éviter IDOR
     */
    public boolean hasAccessToNode(Long userId, Long targetNodeId) {
        // Récupérer les permissions de l'utilisateur
        List<UserPermission> permissions = userPermissionRepository.findByUser_Id(userId);
        
        for (UserPermission permission : permissions) {
            if (permission.getPermissionType().equals("ADMIN")) {
                return true;  // ADMIN a accès à tout
            }
            
            Long rootNodeId = permission.getRootNodeId();
            
            // Vérifier si le nœud cible est dans la sous-arborescence du rootNodeId
            boolean isInSubtree = isNodeInSubtree(rootNodeId, targetNodeId);
            
            if (isInSubtree) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Vérifie si un nœud est dans la sous-arborescence d'un autre nœud
     */
    private boolean isNodeInSubtree(Long rootNodeId, Long targetNodeId) {
        if (rootNodeId.equals(targetNodeId)) {
            return true;
        }
        
        // Récupérer tous les enfants du root et vérifier récursivement
        List<Person> children = getChildrenOfPerson(rootNodeId);
        for (Person child : children) {
            if (child.getId().equals(targetNodeId)) {
                return true;
            }
            if (isNodeInSubtree(child.getId(), targetNodeId)) {
                return true;
            }
        }
        
        return false;
    }
}
```

### 4. **Liste ordonnée des micro-tâches**

#### Phase 1 : Fondations (Architecte → Dev)
1. ✅ **Modifier Person.java** - Ajouter `mustChangePassword` et métadonnées
2. ✅ **Modifier Role.java** - Ajouter `rootNodeId` pour CORDO/VIEWER
3. ✅ **Modifier User.java** - Ajouter `mustChangePassword`
4. ✅ **Créer PasswordResetService.java** - Gestion réinitialisation mots de passe
5. ✅ **Modifier application.yml** - Config admin password via env variable

#### Phase 2 : Sécurité (Architecte → Dev)
6. ✅ **Modifier SecurityConfig.java** - Ajouter vérification périmètre côté serveur
7. ✅ **Modifier UserService.java** - Implémenter cycle de vie mots de passe
8. ✅ **Modifier DataInitializer.java** - Créer admin initial avec mustChangePassword=true

#### Phase 3 : Modèle de données (Architecte → Dev)
9. ✅ **Créer DeletionService.java** - Implémenter règles de suppression
10. ✅ **Ajouter méthodes dans PersonRepository** - Validation liens avant suppression

#### Phase 4 : Graphe cliquable (Architecte → Dev)
11. ✅ **Modifier GraphService.java** - Implémenter anti-boucle et dépliement progressif
12. ✅ **Créer DTOs** - PersonDTO, MarriageDTO pour transfert AJAX

#### Phase 5 : Internationalisation complète (Architecte → Dev)
13. ✅ **Étendre messages_fr.json** - Tous les messages nécessaires
14. ✅ **Étendre messages_en.json** - Tous les messages nécessaires
15. ✅ **Ajouter sélecteur de langue dans templates**

#### Phase 6 : Templates Admin (Architecte → Dev)
16. ✅ **Créer admin/dashboard.html** - Console d'administration
17. ✅ **Créer admin/users.html** - Gestion utilisateurs
18. ✅ **Modifier graph.html** - Graphe cliquable avec D3.js

#### Phase 7 : Tests et validation (Tech Lead)
19. ✅ **Créer tests unitaires** - Services, règles de suppression, sécurité
20. ✅ **Tests d'intégration** - Cycle complet CRUD + sécurité

---

## 🎯 VALIDATION DES CRITÈRES D'ACCEPTATION

| Critère | Statut Actuel | Action Requise |
|---------|---------------|-----------------|
| Modèle familial MySQL/JPA | ⚠️ 60% | Modifier Person, Role, User + ajouter mustChangePassword |
| Filiation via mère uniquement | ✅ OK | - |
| Mariages multiples | ✅ OK | - |
| Règles de suppression | ❌ 0% | Créer DeletionService avec validations |
| Sécurité périmètre CORDO/VIEWER | ⚠️ 40% | Modifier SecurityConfig + AuthorizationService |
| Mots de passe par défaut + changement obligatoire | ❌ 0% | Ajouter mustChangePassword dans modèles + logique cycle de vie |
| Internationalisation fr.json/en.json | ✅ 50% | Étendre messages + ajouter sélecteur UI |
| Graphe cliquable progressif | ⚠️ 30% | Implémenter anti-boucle + dépliement AJAX |
| Infrastructure Maven/Docker | ✅ OK | - |

---

## 📋 PROTOCOLE D'EXÉCUTION STRICT

### RÔLES & HYGIÈNE D'EXÉCUTION LOCALE
- **SUPERVISEUR** : maintient le périmètre monolithique, découpe en micro-tâches courtes et testables, vérifie les critères d'acceptation, et **stoppe / demande de l'aide si une même erreur ou boucle d'outil se répète 2 fois**.
- **ARCHITECTE** : conçoit l'arborescence Maven, le schéma MySQL/JPA, la logique de sous-arborescence (anti-boucle), la sécurité + cycle de vie des mots de passe, les contrôleurs MVC, la vue graphe Thymeleaf et le chargement `fr.json` / `en.json`.
- **TECH LEAD** : fixe les règles de validation, transactions, sécurité (périmètre CORDO/VIEWER, règles de suppression de nœud/lien) et tests, et fait des revues de code concises.
- **DEV** : exécute **une seule micro-tâche à la fois** sur un périmètre réduit de fichiers. Ne réécris pas des fichiers entiers inchangés inutilement ; garde les réponses courtes pour préserver la fenêtre de contexte.

### PRÉFIXE DE RÔLE
- Préfixe chaque intervention par le rôle actif (`[SUPERVISEUR]`, `[ARCHITECTE]`, `[TECH LEAD]`, `[DEV]`).

---

## 🚀 PROCHAINE ÉTAPE

Je suis prêt à passer en rôle **[DEV]** pour commencer les modifications. 

**ATTENDRE VALIDATION UTILISATEUR AVANT DE COMMENCER LES MODIFICATIONS !**

---

*Document généré le : 2026-11-23*
*Rôle actuel : ARCHITECTE*
*Prochain rôle : DEV (après validation)*
