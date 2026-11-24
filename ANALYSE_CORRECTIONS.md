# 📋 RAPPORT D'ANALYSE - APPLICATION FAMILIA

**Date :** 2026-11-24  
**Rôle :** SUPERVISEUR → ARCHITECTE  
**Statut :** Analyse terminée - Corrections identifiées

---

## ✅ CE QUI EST DÉJÀ EN PLACE (Bonne base)

### 1. Modèle de données JPA
- ✅ Person.java avec `mustChangePassword`, métadonnées, relations
- ✅ User.java avec `mustChangePassword` et gestion des rôles
- ✅ Role.java avec `rootNodeId` pour CORDO/VIEWER
- ✅ Marriage, FamilyLink existants et corrects

### 2. Infrastructure
- ✅ Maven + Spring Boot 3.2.0 (pom.xml OK)
- ✅ MySQL en Docker (docker-compose.yml OK)
- ✅ Thymeleaf configuré
- ✅ Fichiers i18n fr.json/en.json présents

### 3. Sécurité de base
- ✅ Spring Security avec BCrypt
- ✅ Rôles ADMIN, CORDO, VIEWER définis
- ✅ DataInitializer crée admin initial

### 4. Services existants
- ✅ DeletionService avec règles de suppression
- ✅ GraphService avec anti-boucle (cycle detection)
- ✅ AuthorizationService avec vérification périmètre
- ✅ PasswordResetService pour gestion mots de passe
- ✅ DTOs PersonDTO, MarriageDTO, UserDTO

---

## ❌ CE QUI MANQUE OU EST INCOMPLET

### 1. **Repository UserRepository** ⚠️ CRITIQUE
```java
// Manque findByUsername et existsByUsername
interface UserRepository extends JpaRepository<User, Long> {
    // Ces méthodes sont appelées mais non implémentées !
}
```
**Correction :** Ajouter les méthodes JPA personnalisées

### 2. **SecurityConfig - getCoordinatorRootNodeId() retourne null** ⚠️ HAUT
```java
public Long getCoordinatorRootNodeId(User user) {
    return null; // Ne fonctionne pas !
}
```
**Correction :** Utiliser AuthorizationService qui a déjà la logique

### 3. **AuthorizationService - getChildrenOfPerson() retourne null** ⚠️ HAUT
```java
private List<Person> getChildrenOfPerson(Long motherId) {
    return null; // Ne fonctionne pas !
}
```
**Correction :** Injecter GraphService ou utiliser FamilyLinkRepository

### 4. **Application.yml - Pas de config mots de passe admin** ⚠️ MOYEN
```yaml
spring:
  security:
    user:
      password: ${ADMIN_PASSWORD:admin123}  # OK mais pas assez sécurisé
```
**Correction :** Ajouter DEFAULT_PASSWORD et forcer changement à première connexion

### 5. **Templates - Pas de sélecteur de langue UI** ⚠️ MOYEN
- ✅ Fichiers i18n existants
- ❌ Sélecteur de langue manquant dans les templates HTML

### 6. **GraphService - getFamilyTree() ne fait pas d'AJAX** ⚠️ MOYEN
```java
public Map<String, Object> getFamilyTree(Long rootNodeId) {
    // Retourne tout l'arbre d'un coup (pas progressif)
}
```
**Correction :** Implémenter endpoints AJAX pour dépliement progressif

### 7. **PersonRepository - Manque méthodes de validation liens** ⚠️ MOYEN
```java
interface PersonRepository extends JpaRepository<Person, Long> {
    // Manque : findAllByMother_Id(), findAllByPerson_id() pour mariages
}
```
**Correction :** Ajouter les méthodes personnalisées

### 8. **DataInitializer - Admin créé sans mustChangePassword=true** ⚠️ BAS
L'admin initial devrait avoir `mustChangePassword = true` pour sécurité

---

## 📋 LISTE DES CORRECTIONS À APPLIQUER (Priorisées)

### Priorité 1 - CRITIQUE (Application ne fonctionne pas)

#### [DEV] Tâche 1.1 : Corriger UserRepository
**Fichier :** `src/main/java/com/familytree/repository/UserRepository.java`  
**Action :** Ajouter méthodes personnalisées JPA

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    
    // À ajouter :
    Optional<User> findByUsernameIgnoreCase(String username);
}
```

#### [DEV] Tâche 1.2 : Corriger AuthorizationService.getChildrenOfPerson()
**Fichier :** `src/main/java/com/familytree/service/AuthorizationService.java`  
**Action :** Injecter FamilyLinkRepository ou GraphService

```java
@Autowired
private FamilyLinkRepository familyLinkRepository;

private List<Person> getChildrenOfPerson(Long motherId) {
    return familyLinkRepository.findAllByMother_Id(motherId).stream()
        .map(FamilyLink::getChild)
        .filter(Objects::nonNull)
        .toList();
}
```

#### [DEV] Tâche 1.3 : Corriger SecurityConfig.getCoordinatorRootNodeId()
**Fichier :** `src/main/java/com/familytree/config/SecurityConfig.java`  
**Action :** Utiliser AuthorizationService existant

```java
// Remplacer par appel à authorizationService.getCoordinatorRootNodeId(user)
```

### Priorité 2 - HAUT (Sécurité et fonctionnalités clés)

#### [DEV] Tâche 2.1 : Ajouter méthodes PersonRepository
**Fichier :** `src/main/java/com/familytree/repository/PersonRepository.java`  
**Action :** Ajouter méthodes personnalisées pour validation liens

```java
interface PersonRepository extends JpaRepository<Person, Long> {
    List<Marriage> findAllByPerson_id(Long personId);
    List<FamilyLink> findAllByMother_Id(Long motherId);
}
```

#### [DEV] Tâche 2.2 : Forcer mustChangePassword pour admin initial
**Fichier :** `src/main/java/com/familytree/config/DataInitializer.java`  
**Action :** Modifier création admin pour `mustChangePassword = true`

### Priorité 3 - MOYEN (Améliorations)

#### [DEV] Tâche 3.1 : Ajouter sélecteur de langue dans templates
**Fichiers :** graph.html, index.html  
**Action :** Ajouter select box pour changement de langue persistant en session

#### [DEV] Tâche 3.2 : Implémenter endpoints AJAX GraphService
**Fichier :** `src/main/java/com/familytree/service/GraphService.java` + Controller  
**Action :** Créer endpoints @GetMapping pour dépliement progressif

### Priorité 4 - BAS (Optimisations)

#### [DEV] Tâche 4.1 : Ajouter DEFAULT_PASSWORD dans application.yml
**Fichier :** `src/main/resources/application.yml`  
**Action :** Configurer mot de passe par défaut sécurisé

---

## 🎯 VALIDATION DES CRITÈRES D'ACCEPTATION

| Critère | Statut Actuel | Action Requise | Priorité |
|---------|---------------|-----------------|----------|
| Modèle familial MySQL/JPA | ✅ 90% | Ajouter méthodes repos | P2 |
| Filiation via mère uniquement | ✅ OK | - | - |
| Mariages multiples | ✅ OK | - | - |
| Règles de suppression | ✅ 80% | Ajouter validation liens | P1 |
| Sécurité périmètre CORDO/VIEWER | ⚠️ 60% | Corriger null returns | P1 |
| Mots de passe par défaut + changement obligatoire | ⚠️ 70% | Forcer admin initial | P2 |
| Internationalisation fr.json/en.json | ✅ 50% | Ajouter sélecteur UI | P3 |
| Graphe cliquable progressif | ⚠️ 40% | Implémenter AJAX | P3 |
| Infrastructure Maven/Docker | ✅ OK | - | - |

---

## 📋 PROTOCOLE D'EXÉCUTION STRICT (À suivre)

### RÔLES & HYGIÈNE D'EXÉCUTION LOCALE
- **[SUPERVISEUR]** : maintient le périmètre monolithique, découpe en micro-tâches courtes et testables, vérifie les critères d'acceptation, stoppe si erreur répétée 2 fois
- **[ARCHITECTE]** : conçoit l'arborescence Maven, schéma MySQL/JPA, logique de sous-arborescence (anti-boucle), sécurité + cycle de vie mots de passe, contrôleurs MVC, vue graphe Thymeleaf, chargeur fr.json/en.json
- **[TECH LEAD]** : fixe les règles de validation, transactions, sécurité (périmètre CORDO/VIEWER, règles de suppression) et tests, fait des revues de code concises
- **[DEV]** : exécute **une seule micro-tâche à la fois** sur un périmètre réduit. Ne réécris pas des fichiers entiers inchangés inutilement ; garde les réponses courtes

### PRÉFIXE DE RÔLE
- Préfixer chaque intervention par le rôle actif (`[SUPERVISEUR]`, `[ARCHITECTE]`, `[TECH LEAD]`, `[DEV]`)

---

## 🚀 PROCHAINE ÉTAPE

**VALIDATION REQUISE AVANT DE COMMENCER LES MODIFICATIONS !**

Les corrections sont classées par priorité :
1. **CRITIQUE** - Application ne fonctionne pas (UserRepository, AuthorizationService)
2. **HAUT** - Sécurité et fonctionnalités clés (PersonRepository, admin initial)
3. **MOYEN** - Améliorations UX (sélecteur langue, AJAX graphe)
4. **BAS** - Optimisations (config mots de passe)

---

*Document généré le : 2026-11-24*  
*Rôle actuel : SUPERVISEUR/ARCHITECTE*  
*Prochain rôle : DEV (après validation)*
