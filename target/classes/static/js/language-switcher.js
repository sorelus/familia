/**
 * Language Switcher - Gestion de la langue pour l'application
 */

const LanguageSwitcher = {
    // Fichiers de traduction
    translationFiles: {
        'fr': '/i18n/messages_fr.json',
        'en': '/i18n/messages_en.json'
    },
    
    // Langue actuelle (défaut : français)
    currentLang: 'fr',
    
    /**
     * Charge les traductions pour une langue donnée
     */
    async loadTranslations(lang) {
        try {
            const response = await fetch(this.translationFiles[lang]);
            if (!response.ok) {
                throw new Error('Erreur de chargement des traductions');
            }
            
            const translations = await response.json();
            this.translations = translations;
            this.applyTranslations();
        } catch (error) {
            console.error('Erreur lors du chargement des traductions:', error);
        }
    },
    
    /**
     * Applique les traductions à l'interface
     */
    applyTranslations() {
        if (!this.translations) return;
        
        // Remplacer le texte de tous les éléments avec la classe .translate
        document.querySelectorAll('[data-translate]').forEach(element => {
            const key = element.getAttribute('data-translate');
            const text = this.translations[key] || '';
            
            // Si l'élément a du contenu HTML, on utilise innerHTML
            if (element.hasAttribute('data-html')) {
                element.innerHTML = text;
            } else {
                element.textContent = text;
            }
        });
        
        // Mettre à jour le sélecteur de langue
        const langSelector = document.getElementById('language-selector');
        if (langSelector) {
            langSelector.value = this.currentLang;
        }
    },
    
    /**
     * Change la langue actuelle
     */
    changeLanguage(lang) {
        this.currentLang = lang;
        
        // Sauvegarder la préférence dans le localStorage
        localStorage.setItem('preferredLanguage', lang);
        
        // Recharger les traductions
        this.loadTranslations(lang);
        
        // Mettre à jour l'attribut html-lang
        document.documentElement.setAttribute('lang', lang);
    },
    
    /**
     * Récupère une traduction par clé
     */
    get(key) {
        if (!this.translations) return '';
        return this.translations[key] || key;
    }
};

// Initialiser le language switcher au chargement de la page
document.addEventListener('DOMContentLoaded', function() {
    // Charger la langue préférée ou utiliser le défaut
    const savedLang = localStorage.getItem('preferredLanguage') || 'fr';
    LanguageSwitcher.currentLang = savedLang;
    
    // Charger les traductions
    LanguageSwitcher.loadTranslations(savedLang);
});

// Fonction globale pour changer de langue depuis l'interface
window.changeLanguage = function(lang) {
    LanguageSwitcher.changeLanguage(lang);
};
