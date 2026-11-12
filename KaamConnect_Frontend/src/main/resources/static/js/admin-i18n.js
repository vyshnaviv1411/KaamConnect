
(function () {
    "use strict";

    const storageKey = "kaamconnect-language";

    const translations = {
        te: {
            "Overview": "అవలోకనం",
            "Customers": "కస్టమర్లు",
            "Workers": "వర్కర్లు",
            "Identity Verification": "గుర్తింపు ధృవీకరణ",
            "Skill Verification": "నైపుణ్య ధృవీకరణ",
            "Service Categories": "సేవా వర్గాలు",
            "Inspection Fees": "తనిఖీ రుసుములు",
            "Complaints": "ఫిర్యాదులు",
            "Admin Account": "అడ్మిన్ ఖాతా",
            "Admin Profile": "అడ్మిన్ ప్రొఫైల్",
            "PLATFORM": "ప్లాట్‌ఫారమ్",
            "USER MANAGEMENT": "వినియోగదారుల నిర్వహణ",
            "VERIFICATION": "ధృవీకరణ",
            "PLATFORM SETTINGS": "ప్లాట్‌ఫారమ్ సెట్టింగ్‌లు",
            "Need assistance?": "సహాయం కావాలా?",
            "We're here to help.": "మీకు సహాయం చేయడానికి మేమున్నాం.",
            "Sign out": "లాగ్ అవుట్",
            "KAAMCONNECT WORKSPACE": "కామ్‌కనెక్ట్ వర్క్‌స్పేస్",
            "Choose language": "భాషను ఎంచుకోండి",
            "ADMIN WORKSPACE": "అడ్మిన్ వర్క్‌స్పేస్",
            "Administration / Overview": "నిర్వహణ / అవలోకనం",
            "Platform control center": "ప్లాట్‌ఫారమ్ నియంత్రణ కేంద్రం",
            "Monitor your marketplace, manage accounts and maintain a trusted service ecosystem.": "మీ మార్కెట్‌ప్లేస్‌ను పర్యవేక్షించండి, ఖాతాలను నిర్వహించండి మరియు విశ్వసనీయ సేవా వ్యవస్థను కొనసాగించండి.",
            "Refresh overview": "అవలోకనాన్ని రిఫ్రెష్ చేయండి",
            "We couldn't load platform statistics right now. Please check the backend connection and try again.": "ప్రస్తుతం ప్లాట్‌ఫారమ్ గణాంకాలను లోడ్ చేయలేకపోయాము. బ్యాకెండ్ కనెక్షన్‌ను తనిఖీ చేసి మళ్లీ ప్రయత్నించండి.",
            "Try again": "మళ్లీ ప్రయత్నించండి",
            "PLATFORM OVERVIEW": "ప్లాట్‌ఫారమ్ అవలోకనం",
            "Community at a glance": "కమ్యూనిటీ ఒక చూపులో",
            "Backend statistics": "బ్యాకెండ్ గణాంకాలు",
            "ALL ACCOUNTS": "అన్ని ఖాతాలు",
            "Total registered users": "మొత్తం నమోదైన వినియోగదారులు",
            "CUSTOMER COMMUNITY": "కస్టమర్ కమ్యూనిటీ",
            "Registered customers": "నమోదైన కస్టమర్లు",
            "PROFESSIONAL NETWORK": "వృత్తిపరమైన నెట్‌వర్క్",
            "Registered workers": "నమోదైన వర్కర్లు",
            "ADMINISTRATORS": "అడ్మినిస్ట్రేటర్లు",
            "Platform administrators": "ప్లాట్‌ఫారమ్ అడ్మినిస్ట్రేటర్లు",
            "ACCOUNT HEALTH": "ఖాతాల స్థితి",
            "Account status distribution": "ఖాతాల స్థితి పంపిణీ",
            "Current account states reported by the backend.": "బ్యాకెండ్ నివేదించిన ప్రస్తుత ఖాతా స్థితులు.",
            "Active accounts": "క్రియాశీల ఖాతాలు",
            "Accounts currently active": "ప్రస్తుతం క్రియాశీలంగా ఉన్న ఖాతాలు",
            "Inactive accounts": "నిష్క్రియ ఖాతాలు",
            "Accounts currently inactive": "ప్రస్తుతం నిష్క్రియంగా ఉన్న ఖాతాలు",
            "Blocked accounts": "బ్లాక్ చేసిన ఖాతాలు",
            "Accounts currently blocked": "ప్రస్తుతం బ్లాక్ చేసిన ఖాతాలు",
            "PEOPLE & TRUST": "వ్యక్తులు మరియు నమ్మకం",
            "Management center": "నిర్వహణ కేంద్రం",
            "Open the administration areas that manage the KaamConnect community.": "కామ్‌కనెక్ట్ కమ్యూనిటీని నిర్వహించే అడ్మిన్ విభాగాలను తెరవండి.",
            "Customer accounts, status controls and customer history.": "కస్టమర్ ఖాతాలు, స్థితి నియంత్రణలు మరియు కస్టమర్ చరిత్ర.",
            "Professional accounts, status and account history.": "వృత్తిపరమైన ఖాతాలు, స్థితి మరియు ఖాతా చరిత్ర.",
            "Review identity verification records.": "గుర్తింపు ధృవీకరణ రికార్డులను పరిశీలించండి.",
            "Review worker skill verification.": "వర్కర్ నైపుణ్య ధృవీకరణను పరిశీలించండి.",
            "PLATFORM OPERATIONS": "ప్లాట్‌ఫారమ్ కార్యకలాపాలు",
            "Configuration & support": "కాన్ఫిగరేషన్ మరియు మద్దతు",
            "Maintain marketplace services, fees and customer support.": "మార్కెట్‌ప్లేస్ సేవలు, రుసుములు మరియు కస్టమర్ మద్దతును నిర్వహించండి.",
            "Categories and service specializations.": "వర్గాలు మరియు సేవా ప్రత్యేకతలు.",
            "Inspection fee configuration.": "తనిఖీ రుసుము కాన్ఫిగరేషన్.",
            "Customer complaints and resolution workflows.": "కస్టమర్ ఫిర్యాదులు మరియు పరిష్కార ప్రక్రియలు.",
            "Administrator profile and account details.": "అడ్మినిస్ట్రేటర్ ప్రొఫైల్ మరియు ఖాతా వివరాలు.",
            "Responsible platform management": "బాధ్యతాయుతమైన ప్లాట్‌ఫారమ్ నిర్వహణ",
            "Verification, account actions and complaint handling help maintain a reliable marketplace for everyone.": "ధృవీకరణ, ఖాతా చర్యలు మరియు ఫిర్యాదుల నిర్వహణ అందరికీ విశ్వసనీయమైన మార్కెట్‌ప్లేస్‌ను కొనసాగించడంలో సహాయపడతాయి.",
            "ADMINISTRATION WORKSPACE": "అడ్మినిస్ట్రేషన్ వర్క్‌స్పేస్",
            "This administration module will be implemented with its complete backend integration, permissions, validation, search, filters and management actions in the Admin module phase.": "ఈ అడ్మిన్ మాడ్యూల్ పూర్తి బ్యాకెండ్ అనుసంధానం, అనుమతులు, ధృవీకరణ, శోధన, ఫిల్టర్లు మరియు నిర్వహణ చర్యలతో అడ్మిన్ మాడ్యూల్ దశలో అమలు చేయబడుతుంది.",
            "Back to Control Center": "నియంత్రణ కేంద్రానికి తిరిగి వెళ్లండి"
        },

        hi: {
            "Overview": "अवलोकन",
            "Customers": "ग्राहक",
            "Workers": "वर्कर",
            "Identity Verification": "पहचान सत्यापन",
            "Skill Verification": "कौशल सत्यापन",
            "Service Categories": "सेवा श्रेणियाँ",
            "Inspection Fees": "निरीक्षण शुल्क",
            "Complaints": "शिकायतें",
            "Admin Account": "एडमिन खाता",
            "Admin Profile": "एडमिन प्रोफ़ाइल",
            "PLATFORM": "प्लेटफ़ॉर्म",
            "USER MANAGEMENT": "उपयोगकर्ता प्रबंधन",
            "VERIFICATION": "सत्यापन",
            "PLATFORM SETTINGS": "प्लेटफ़ॉर्म सेटिंग्स",
            "Need assistance?": "क्या आपको सहायता चाहिए?",
            "We're here to help.": "हम आपकी मदद के लिए हैं।",
            "Sign out": "लॉग आउट",
            "KAAMCONNECT WORKSPACE": "कामकनेक्ट कार्यक्षेत्र",
            "Choose language": "भाषा चुनें",
            "ADMIN WORKSPACE": "एडमिन कार्यक्षेत्र",
            "Administration / Overview": "प्रशासन / अवलोकन",
            "Platform control center": "प्लेटफ़ॉर्म नियंत्रण केंद्र",
            "Monitor your marketplace, manage accounts and maintain a trusted service ecosystem.": "अपने मार्केटप्लेस की निगरानी करें, खाते प्रबंधित करें और विश्वसनीय सेवा व्यवस्था बनाए रखें।",
            "Refresh overview": "अवलोकन रीफ़्रेश करें",
            "We couldn't load platform statistics right now. Please check the backend connection and try again.": "अभी प्लेटफ़ॉर्म आँकड़े लोड नहीं हो सके। बैकएंड कनेक्शन जाँचें और फिर प्रयास करें।",
            "Try again": "फिर प्रयास करें",
            "PLATFORM OVERVIEW": "प्लेटफ़ॉर्म अवलोकन",
            "Community at a glance": "कम्युनिटी एक नज़र में",
            "Backend statistics": "बैकएंड आँकड़े",
            "ALL ACCOUNTS": "सभी खाते",
            "Total registered users": "कुल पंजीकृत उपयोगकर्ता",
            "CUSTOMER COMMUNITY": "ग्राहक समुदाय",
            "Registered customers": "पंजीकृत ग्राहक",
            "PROFESSIONAL NETWORK": "पेशेवर नेटवर्क",
            "Registered workers": "पंजीकृत वर्कर",
            "ADMINISTRATORS": "एडमिनिस्ट्रेटर",
            "Platform administrators": "प्लेटफ़ॉर्म एडमिनिस्ट्रेटर",
            "ACCOUNT HEALTH": "खाता स्थिति",
            "Account status distribution": "खाता स्थिति का विवरण",
            "Current account states reported by the backend.": "बैकएंड द्वारा बताई गई वर्तमान खाता स्थितियाँ।",
            "Active accounts": "सक्रिय खाते",
            "Accounts currently active": "वर्तमान में सक्रिय खाते",
            "Inactive accounts": "निष्क्रिय खाते",
            "Accounts currently inactive": "वर्तमान में निष्क्रिय खाते",
            "Blocked accounts": "ब्लॉक किए गए खाते",
            "Accounts currently blocked": "वर्तमान में ब्लॉक किए गए खाते",
            "PEOPLE & TRUST": "लोग और भरोसा",
            "Management center": "प्रबंधन केंद्र",
            "Open the administration areas that manage the KaamConnect community.": "कामकनेक्ट समुदाय का प्रबंधन करने वाले एडमिन अनुभाग खोलें।",
            "Customer accounts, status controls and customer history.": "ग्राहक खाते, स्थिति नियंत्रण और ग्राहक इतिहास।",
            "Professional accounts, status and account history.": "पेशेवर खाते, स्थिति और खाता इतिहास।",
            "Review identity verification records.": "पहचान सत्यापन रिकॉर्ड की समीक्षा करें।",
            "Review worker skill verification.": "वर्कर कौशल सत्यापन की समीक्षा करें।",
            "PLATFORM OPERATIONS": "प्लेटफ़ॉर्म संचालन",
            "Configuration & support": "कॉन्फ़िगरेशन और सहायता",
            "Maintain marketplace services, fees and customer support.": "मार्केटप्लेस सेवाएँ, शुल्क और ग्राहक सहायता प्रबंधित करें।",
            "Categories and service specializations.": "श्रेणियाँ और सेवा विशेषज्ञताएँ।",
            "Inspection fee configuration.": "निरीक्षण शुल्क कॉन्फ़िगरेशन।",
            "Customer complaints and resolution workflows.": "ग्राहक शिकायतें और समाधान प्रक्रियाएँ।",
            "Administrator profile and account details.": "एडमिनिस्ट्रेटर प्रोफ़ाइल और खाता विवरण।",
            "Responsible platform management": "जिम्मेदार प्लेटफ़ॉर्म प्रबंधन",
            "Verification, account actions and complaint handling help maintain a reliable marketplace for everyone.": "सत्यापन, खाता गतिविधियाँ और शिकायत प्रबंधन सभी के लिए विश्वसनीय मार्केटप्लेस बनाए रखने में मदद करते हैं।",
            "ADMINISTRATION WORKSPACE": "एडमिन कार्यक्षेत्र",
            "This administration module will be implemented with its complete backend integration, permissions, validation, search, filters and management actions in the Admin module phase.": "यह एडमिन मॉड्यूल पूर्ण बैकएंड एकीकरण, अनुमतियों, सत्यापन, खोज, फ़िल्टर और प्रबंधन कार्यों के साथ एडमिन मॉड्यूल चरण में लागू किया जाएगा।",
            "Back to Control Center": "नियंत्रण केंद्र पर वापस जाएँ"
        }
    };

    function normalize(value) {
        return value.replace(/\s+/g, " ").trim();
    }

    const originalNodes = [];

    const walker = document.createTreeWalker(
        document.body,
        NodeFilter.SHOW_TEXT,
        {
            acceptNode(node) {
                const parent = node.parentElement;

                if (!parent ||
                    parent.closest("script,style,noscript,select,option")) {
                    return NodeFilter.FILTER_REJECT;
                }

                return normalize(node.nodeValue)
                    ? NodeFilter.FILTER_ACCEPT
                    : NodeFilter.FILTER_REJECT;
            }
        }
    );

    while (walker.nextNode()) {
        originalNodes.push({
            node: walker.currentNode,
            english: walker.currentNode.nodeValue
        });
    }

    function applyLanguage(language) {

        const safeLanguage = ["en", "te", "hi"].includes(language)
            ? language
            : "en";

        const dictionary = translations[safeLanguage] || {};

        originalNodes.forEach(item => {
            item.node.nodeValue = item.english;
        });

        originalNodes.forEach(item => {

            const translated = dictionary[normalize(item.english)];

            if (translated === undefined) {
                return;
            }

            const leading = (item.english.match(/^\s*/) || [""])[0];
            const trailing = (item.english.match(/\s*$/) || [""])[0];

            item.node.nodeValue = leading + translated + trailing;
        });

        document.documentElement.lang = safeLanguage;

        const selector = document.getElementById("kcLanguageSelect");

        if (selector && selector.value !== safeLanguage) {
            selector.value = safeLanguage;
        }

        const titles = {
            en: "Admin Control Center | KaamConnect",
            te: "అడ్మిన్ నియంత్రణ కేంద్రం | KaamConnect",
            hi: "एडमिन नियंत्रण केंद्र | KaamConnect"
        };

        document.title = titles[safeLanguage];

        try {
            localStorage.setItem(storageKey, safeLanguage);
        } catch (error) {
            console.warn("Could not save dashboard language.", error);
        }
    }

    document.addEventListener("DOMContentLoaded", function () {

        if (!document.body.classList.contains("kc-admin-dashboard")) {
            return;
        }

        const selector = document.getElementById("kcLanguageSelect");

        let savedLanguage = "en";

        try {
            savedLanguage =
                localStorage.getItem(storageKey) ||
                selector?.value ||
                "en";
        } catch (error) {
            savedLanguage = selector?.value || "en";
        }

        applyLanguage(savedLanguage);

        if (selector) {
            selector.addEventListener("change", function () {
                applyLanguage(selector.value);
            });
        }

        console.log(
            "KaamConnect Admin translations initialized:",
            savedLanguage
        );
    });
})();
