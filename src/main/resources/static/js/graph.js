/**
 * Graph.js - Logique du graphe généalogique interactif avec D3.js
 * Rendu des nœuds, clics, dépliement progressif, anti-boucle
 */

let graphData = null;           // Données complètes du graphe
let currentRootNode = null;     // Nœud racine actuel
let expandedNodes = new Set();  // Nœuds actuellement dépliés

// Configuration D3.js
const CONFIG = {
    nodeRadius: 40,
    linkWidth: 2,
    linkColor: '#999',
    nodeColor: (d) => d.gender === 'HOMME' ? '#3498db' : '#e74c3c',
    fontFamily: 'Arial, sans-serif',
    fontSize: 12,
    zoomScale: 1.0,
    minZoom: 0.5,
    maxZoom: 3.0
};

/**
 * Initialise le graphe avec les données reçues du serveur
 * @param {Object} data - Données JSON avec structure {root, children, expandedNodes}
 */
function initializeGraph(data) {
    graphData = data;
    currentRootNode = data.root;
    
    // Charger les nœuds déjà dépliés
    if (data.expandedNodes) {
        data.expandedNodes.forEach(id => expandedNodes.add(id));
    }
    
    renderGraph();
}

/**
 * Rendu initial du graphe à partir des données racine
 */
function renderGraph() {
    const container = document.getElementById('graph-container');
    if (!container) return;

    // Nettoyer le conteneur précédent
    container.innerHTML = '';

    // Créer SVG
    const width = container.clientWidth;
    const height = Math.max(container.clientHeight, 600);
    
    const svg = d3.select(container)
        .append('svg')
        .attr('width', width)
        .attr('height', height)
        .call(d3.zoom().on('zoom', (event) => {
            const g = svg.select('g');
            g.attr('transform', event.transform);
        }))
        .append('g');

    // Créer lien entre nœuds (horizontal pour mère-enfant, vertical pour mariages)
    const link = svg.append('g').attr('class', 'links');

    // Créer nœuds (cercles avec texte)
    const nodeGroup = svg.append('g').attr('class', 'nodes');

    renderNodeStructure(svg, link, nodeGroup, graphData.root);
    
    // Afficher message d'aide
    showHelpMessage();
}

/**
 * Rend la structure complète du graphe (tous les descendants)
 */
function renderNodeStructure(svg, linkGroup, nodeGroup, rootPerson) {
    const data = buildTreeData(rootPerson);
    
    const links = data.links;
    const nodes = data.nodes;

    // Lien entre nœuds
    const linkSelection = linkGroup.selectAll('.link')
        .data(links, d => d.target.id);

    linkSelection.exit().remove();

    const linkEnter = linkSelection.enter().append('line')
        .attr('class', 'link')
        .attr('stroke', CONFIG.linkColor)
        .attr('stroke-width', CONFIG.linkWidth);

    linkEnter.merge(linkSelection)
        .on('click', (event, d) => handleLinkClick(event, d));

    // Nœuds
    const nodeSelection = nodeGroup.selectAll('.node')
        .data(nodes, d => d.id);

    nodeSelection.exit().remove();

    const nodeEnter = nodeSelection.enter().append('g')
        .attr('class', (d) => `node gender-${d.gender.toLowerCase()}`)
        .attr('transform', d => `translate(${d.x},${d.y})`)
        .on('click', (event, d) => handleNodeClick(event, d));

    // Cercle du nœud
    nodeEnter.append('circle')
        .attr('r', CONFIG.nodeRadius)
        .attr('fill', (d) => CONFIG.nodeColor(d.gender))
        .attr('stroke', '#fff')
        .attr('stroke-width', 2);

    // Texte du nœud (prénom + nom)
    nodeEnter.append('text')
        .attr('dy', -5)
        .attr('text-anchor', 'middle')
        .style('font-size', CONFIG.fontSize + 'px')
        .style('font-weight', 'bold')
        .text(d => d.firstName ? d.firstName.substring(0, 1) + '. ' + 
                  (d.lastName || '') : '');

    nodeEnter.merge(nodeSelection)
        .on('mouseover', handleNodeMouseover)
        .on('mouseout', handleNodeMouseout);

    renderLinks(svg, links);
}

/**
 * Rend uniquement les liens pour le dépliement progressif
 */
function renderLinks(svg, links) {
    const linkSelection = svg.selectAll('.link').data(links, d => d.target.id);
    
    linkSelection.exit().remove();
    
    const linkEnter = linkSelection.enter().append('line')
        .attr('stroke', CONFIG.linkColor)
        .attr('stroke-width', CONFIG.linkWidth);

    linkEnter.merge(linkSelection)
        .on('click', (event, d) => handleLinkClick(event, d));
}

/**
 * Construit la structure de l'arbre complète avec D3 hierarchy
 */
function buildTreeData(rootPerson) {
    // Collecte tous les enfants récursivement
    const allNodes = new Map();
    allNodes.set(rootPerson.id, {
        id: rootPerson.id,
        firstName: rootPerson.firstName,
        lastName: rootPerson.lastName,
        birthDate: rootPerson.birthDate,
        city: rootPerson.city,
        gender: rootPerson.gender,
        x: 0,
        y: 0,
        depth: 0,
        children: [],
        marriages: rootPerson.marriages || []
    });

    // Récursivement collecter tous les descendants
    function collectDescendants(personId, parentDepth) {
        const person = findPersonById(personId);
        if (!person) return;

        const node = allNodes.get(personId) || {
            id: person.id,
            firstName: person.firstName,
            lastName: person.lastName,
            birthDate: person.birthDate,
            city: person.city,
            gender: person.gender,
            x: 0,
            y: 0,
            depth: parentDepth + 1,
            children: [],
            marriages: person.marriages || []
        };

        // Récupérer enfants (via FamilyLink - mère-enfant uniquement)
        const children = GraphService.getChildrenOfPerson(personId);
        
        if (children.length > 0) {
            node.children = children.map(child => ({
                id: child.id,
                firstName: child.firstName,
                lastName: child.lastName,
                birthDate: child.birthDate,
                city: child.city,
                gender: child.gender,
                x: 0,
                y: 0,
                depth: parentDepth + 1,
                children: [],
                marriages: child.marriages || []
            }));
        }

        allNodes.set(personId, node);

        // Récursiver pour chaque enfant
        node.children.forEach(child => collectDescendants(child.id, parentDepth + 1));
    }

    collectDescendants(rootPerson.id, 0);

    // Convertir en format D3 hierarchy
    const nodesArray = Array.from(allNodes.values());

    return {
        nodes: nodesArray,
        links: buildLinks(nodesArray)
    };
}

/**
 * Construit les liens entre nœuds (parents-enfants et mariages)
 */
function buildLinks(nodes) {
    const linkMap = new Map();

    nodes.forEach(node => {
        // Lien mère-enfant pour chaque enfant
        node.children.forEach(child => {
            if (!linkMap.has(`${node.id}-${child.id}`)) {
                linkMap.set(`${node.id}-${child.id}`, {
                    source: node,
                    target: child,
                    type: 'children'
                });
            }
        });

        // Liens de mariage (horizontal)
        if (node.marriages && node.marriages.length > 0) {
            node.marriages.forEach(marriage => {
                const spouse = marriage.spouse;
                if (spouse && !linkMap.has(`${node.id}-${spouse.id}`)) {
                    linkMap.set(`${node.id}-${spouse.id}`, {
                        source: node,
                        target: spouse,
                        type: 'marriage'
                    });
                }
            });
        }
    });

    return Array.from(linkMap.values());
}

/**
 * Trouve un nœud par son ID
 */
function findPersonById(id) {
    if (graphData && graphData.allNodes) {
        const node = graphData.allNodes.get(id);
        return node ? { id: node.id, firstName: node.firstName, lastName: node.lastName } : null;
    }
    return null;
}

/**
 * Gère le clic sur un nœud (détails progressifs)
 */
function handleNodeClick(event, node) {
    event.stopPropagation();

    const nodeId = node.id;
    
    // Déterminer l'action à effectuer
    if (!expandedNodes.has(nodeId)) {
        // Si le nœud n'est pas déplié, déplier ses enfants (si FEMME)
        expandNode(node);
    } else {
        // Si déplié, replier
        collapseNode(node);
    }

    renderGraph();
}

/**
 * Déplie un nœud (affiche ses enfants et descendants)
 */
function expandNode(node) {
    expandedNodes.add(node.id);

    // Récupérer tous les enfants de ce nœud
    const allChildren = GraphService.getChildrenOfPerson(node.id);
    
    allChildren.forEach(child => {
        if (!expandedNodes.has(child.id)) {
            expandedNodes.add(child.id);
            
            // Déplier récursivement les enfants de l'enfant (jusqu'à 3 niveaux max)
            expandDescendants(child.id, 0);
        }
    });

    // Afficher le message d'information
    showNodeInfo(node);
}

/**
 * Déplie récursivement les descendants
 */
function expandDescendants(parentId, depth) {
    if (depth >= 3) return; // Limiter à 3 niveaux

    GraphService.getChildrenOfPerson(parentId).forEach(child => {
        if (!expandedNodes.has(child.id)) {
            expandedNodes.add(child.id);
            expandDescendants(child.id, depth + 1);
        }
    });
}

/**
 * Replie un nœud (cache ses enfants)
 */
function collapseNode(node) {
    expandedNodes.delete(node.id);
    
    // Replier récursivement tous les descendants
    const nodeData = findPersonById(node.id);
    if (nodeData) {
        GraphService.getChildrenOfPerson(node.id).forEach(child => {
            expandNodes.delete(child.id);
            expandDescendants(child.id, 0);
        });
    }
}

/**
 * Gère le clic sur un lien (navigation)
 */
function handleLinkClick(event, link) {
    event.stopPropagation();

    const targetType = link.type;
    
    if (targetType === 'children') {
        // Cliquer pour déplier les enfants du parent
        expandNode(link.source);
    } else if (targetType === 'marriage') {
        // Naviguer vers le conjoint
        handleSpouseClick(link.target);
    }
}

/**
 * Gère le clic sur un conjoint (mariage)
 */
function handleSpouseClick(spouse) {
    // Déterminer la racine du graphe depuis le spouse
    const spouseData = findPersonById(spouse.id);
    
    if (spouseData && graphData.root) {
        // Afficher les détails du conjoint
        showNodeInfo(spouseData);
        
        // Déplier progressivement depuis ce nœud
        expandDescendants(spouse.id, 0);
    }
}

/**
 * Affiche les informations d'un nœud
 */
function showNodeInfo(node) {
    const infoBox = document.createElement('div');
    infoBox.className = 'node-info';
    infoBox.style.cssText = `
        position: fixed;
        top: 10px;
        right: 10px;
        background: white;
        border: 1px solid #ccc;
        padding: 15px;
        border-radius: 5px;
        box-shadow: 0 2px 10px rgba(0,0,0,0.2);
        max-width: 300px;
        z-index: 1000;
    `;

    const fullName = `${node.firstName} ${node.lastName || ''}`.trim();
    
    infoBox.innerHTML = `
        <h4>${fullName}</h4>
        ${node.birthDate ? `<p><strong>Né(e) le :</strong> ${node.birthDate}</p>` : ''}
        ${node.city ? `<p><strong>Résidence :</strong> ${node.city}</p>` : ''}
        <p><strong>Genre :</strong> ${node.gender === 'HOMME' ? 'Homme' : 'Femme'}</p>
        <hr>
        <a href="#" onclick="collapseNodeById(${node.id})">Replier</a>
    `;

    document.body.appendChild(infoBox);
}

/**
 * Replie un nœud par son ID
 */
function collapseNodeById(nodeId) {
    const node = Array.from(graphData.nodes).find(n => n.id === nodeId);
    if (node) {
        collapsedNodes.delete(node.id);
        renderGraph();
    }
}

/**
 * Affiche le message d'aide pour l'utilisateur
 */
function showHelpMessage() {
    const helpBox = document.createElement('div');
    helpBox.className = 'graph-help';
    helpBox.style.cssText = `
        position: fixed;
        bottom: 10px;
        left: 10px;
        background: rgba(0,0,0,0.8);
        color: white;
        padding: 10px;
        border-radius: 5px;
        font-size: 12px;
        z-index: 1000;
    `;
    
    helpBox.innerHTML = `
        <strong>Guide :</strong><br>
        • Cliquez sur un nœud pour voir les détails<br>
        • Cliquez à nouveau pour déplier/replier<br>
        • Utilisez la molette pour zoomer<br>
        • Glissez pour déplacer le graphe
    `;
    
    document.body.appendChild(helpBox);
}

/**
 * Événement souris sur nœud (tooltip)
 */
function handleNodeMouseover(event, node) {
    event.stopPropagation();
    
    const tooltip = document.getElementById('node-tooltip');
    if (!tooltip) return;

    tooltip.innerHTML = `
        <strong>${node.firstName} ${node.lastName || ''}</strong><br>
        Né(e) le : ${node.birthDate || 'Inconnu'}<br>
        Résidence : ${node.city || 'Inconnu'}<br>
        Genre : ${node.gender === 'HOMME' ? 'Homme' : 'Femme'}
    `;

    tooltip.style.display = 'block';
    tooltip.style.left = (event.pageX + 10) + 'px';
    tooltip.style.top = (event.pageY - 10) + 'px';
}

/**
 * Quitte le survol souris sur nœud
 */
function handleNodeMouseout() {
    const tooltip = document.getElementById('node-tooltip');
    if (tooltip) {
        tooltip.style.display = 'none';
    }
}

// Gestion du redimensionnement de la fenêtre
window.addEventListener('resize', () => {
    if (graphData && graphData.root) {
        renderGraph();
    }
});

// Initialiser le graphe quand les données sont prêtes
document.addEventListener('DOMContentLoaded', () => {
    // Récupérer les données du serveur (déjà chargées dans graph.html)
    const container = document.getElementById('graph-container');
    
    if (container) {
        // Le graphe sera initialisé par GraphController.getSubtreeWithCycleDetection()
        // via l'appel AJAX
    }
});

// Exposer les fonctions globalement pour HTML Thymeleaf
window.GraphService = {
    expandNode: expandNode,
    collapseNode: collapseNode,
    renderGraph: renderGraph
};