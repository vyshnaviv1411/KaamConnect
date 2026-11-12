
(function () {
    "use strict";

    const storageKey = "kaamconnect-language";

    const translations = {
        te: {
            "WORKER WORKSPACE": "వర్కర్ వర్క్‌స్పేస్",
            "YOUR WORKSPACE": "మీ వర్క్‌స్పేస్",
            "Overview": "అవలోకనం",
            "Booking Requests": "బుకింగ్ అభ్యర్థనలు",
            "Inspections": "తనిఖీలు",
            "Quotations": "కొటేషన్లు",
            "Active Jobs": "ప్రస్తుత పనులు",
            "FIND WORK": "పని కనుగొనండి",
            "Job Opportunities": "ఉద్యోగ అవకాశాలు",
            "My Interests": "నా ఆసక్తులు",
            "PROFESSIONAL PROFILE": "వృత్తిపరమైన ప్రొఫైల్",
            "My Profile": "నా ప్రొఫైల్",
            "My Services": "నా సేవలు",
            "Service Areas": "సేవా ప్రాంతాలు",
            "Availability": "అందుబాటు సమయం",
            "Verification": "ధృవీకరణ",
            "Travel Settings": "ప్రయాణ సెట్టింగ్‌లు",
            "My Reviews": "నా సమీక్షలు",
            "Need assistance?": "సహాయం కావాలా?",
            "We're here to help.": "మీకు సహాయం చేయడానికి మేమున్నాం.",
            "Sign out": "లాగ్ అవుట్",
            "KAAMCONNECT WORKSPACE": "కామ్‌కనెక్ట్ వర్క్‌స్పేస్",
            "Choose language": "భాషను ఎంచుకోండి",
            "WORKER": "వర్కర్",

            "YOUR SKILLS. YOUR OPPORTUNITIES.": "మీ నైపుణ్యాలు. మీ అవకాశాలు.",
            "Hello,": "నమస్కారం,",
            "Your professional workspace starts here. Manage service requests, discover new opportunities, organize your work and grow your local reputation.": "మీ వృత్తిపరమైన వర్క్‌స్పేస్ ఇక్కడ ప్రారంభమవుతుంది. సేవా అభ్యర్థనలను నిర్వహించండి, కొత్త అవకాశాలను కనుగొనండి, మీ పనిని క్రమబద్ధీకరించండి మరియు మీ స్థానిక గుర్తింపును పెంచుకోండి.",
            "View Requests": "అభ్యర్థనలను చూడండి",
            "Explore Opportunities": "అవకాశాలను అన్వేషించండి",
            "Manage your schedule": "మీ షెడ్యూల్‌ను నిర్వహించండి",
            "Grow your work": "మీ పనిని అభివృద్ధి చేసుకోండి",

            "YOUR WORK AT A GLANCE": "మీ పని ఒక చూపులో",
            "Keep your work moving": "మీ పనిని ముందుకు తీసుకెళ్లండి",
            "Quick access to the most important parts of your professional workspace.": "మీ వృత్తిపరమైన వర్క్‌స్పేస్‌లో ముఖ్యమైన విభాగాలకు త్వరిత ప్రాప్యత.",
            "Review and respond to incoming service requests.": "వచ్చిన సేవా అభ్యర్థనలను పరిశీలించి స్పందించండి.",
            "Organize customer visits and inspection details.": "కస్టమర్ సందర్శనలు మరియు తనిఖీ వివరాలను నిర్వహించండి.",
            "Prepare, submit and manage your quotations.": "మీ కొటేషన్లను సిద్ధం చేసి సమర్పించండి మరియు నిర్వహించండి.",
            "Keep track of accepted and ongoing work.": "అంగీకరించిన మరియు కొనసాగుతున్న పనులను ట్రాక్ చేయండి.",

            "GROW YOUR BUSINESS": "మీ వ్యాపారాన్ని అభివృద్ధి చేయండి",
            "Find your next opportunity": "మీ తదుపరి అవకాశాన్ని కనుగొనండి",
            "Discover customer-posted work and keep track of opportunities you've shown interest in.": "కస్టమర్లు పోస్ట్ చేసిన పనులను కనుగొని, మీరు ఆసక్తి చూపిన అవకాశాలను ట్రాక్ చేయండి.",
            "NEW POSSIBILITIES": "కొత్త అవకాశాలు",
            "Let the right work find you.": "మీకు సరైన పని మీ దగ్గరకు రావనివ్వండి.",
            "Browse opportunities that match your services, review job details and express interest in work that suits your skills.": "మీ సేవలకు సరిపోయే అవకాశాలను చూడండి, పని వివరాలను పరిశీలించండి మరియు మీ నైపుణ్యాలకు సరిపోయే పనిపై ఆసక్తి చూపండి.",
            "Browse opportunities": "అవకాశాలను చూడండి",
            "View my interests": "నా ఆసక్తులను చూడండి",

            "BUILD YOUR PROFESSIONAL PRESENCE": "మీ వృత్తిపరమైన గుర్తింపును నిర్మించండి",
            "Your professional toolkit": "మీ వృత్తిపరమైన సాధనాలు",
            "Keep your profile, services and work preferences up to date.": "మీ ప్రొఫైల్, సేవలు మరియు పని ప్రాధాన్యతలను తాజాగా ఉంచండి.",
            "Professional Profile": "వృత్తిపరమైన ప్రొఫైల్",
            "Manage your personal and professional details.": "మీ వ్యక్తిగత మరియు వృత్తిపరమైన వివరాలను నిర్వహించండి.",
            "Manage your skills and service offerings.": "మీ నైపుణ్యాలు మరియు సేవలను నిర్వహించండి.",
            "Manage the locations where you work.": "మీరు పనిచేసే ప్రాంతాలను నిర్వహించండి.",
            "Configure your working days and time slots.": "మీ పని రోజులు మరియు సమయాలను సెట్ చేయండి.",
            "Manage identity and professional documents.": "గుర్తింపు మరియు వృత్తిపరమైన పత్రాలను నిర్వహించండి.",
            "Manage your travel origin and service travel details.": "మీ ప్రయాణ ప్రారంభ స్థానం మరియు సేవా ప్రయాణ వివరాలను నిర్వహించండి.",

            "YOUR REPUTATION MATTERS": "మీ గుర్తింపు ముఖ్యం",
            "Every great job builds trust.": "ప్రతి మంచి పని నమ్మకాన్ని పెంచుతుంది.",
            "Keep an eye on customer feedback and use reviews to strengthen your professional presence.": "కస్టమర్ అభిప్రాయాలను గమనించి మీ వృత్తిపరమైన గుర్తింపును మెరుగుపరచుకోండి.",
            "View my reviews": "నా సమీక్షలను చూడండి",
            "YOUR PROFESSIONAL WORKSPACE": "మీ వృత్తిపరమైన వర్క్‌స్పేస్",
            "This workspace is part of KaamConnect's worker platform. Its complete functionality and backend integration will be implemented in the dedicated Worker module batches.": "ఈ వర్క్‌స్పేస్ కామ్‌కనెక్ట్ వర్కర్ ప్లాట్‌ఫారమ్‌లో భాగం. దీని పూర్తి ఫీచర్లు మరియు బ్యాకెండ్ అనుసంధానం ప్రత్యేక వర్కర్ మాడ్యూల్ దశల్లో అమలు చేయబడతాయి.",
            "Back to Overview": "అవలోకనానికి తిరిగి వెళ్లండి"
        },

        hi: {
            "WORKER WORKSPACE": "वर्कर कार्यक्षेत्र",
            "YOUR WORKSPACE": "आपका कार्यक्षेत्र",
            "Overview": "अवलोकन",
            "Booking Requests": "बुकिंग अनुरोध",
            "Inspections": "निरीक्षण",
            "Quotations": "कोटेशन",
            "Active Jobs": "सक्रिय काम",
            "FIND WORK": "काम खोजें",
            "Job Opportunities": "काम के अवसर",
            "My Interests": "मेरी रुचियाँ",
            "PROFESSIONAL PROFILE": "पेशेवर प्रोफ़ाइल",
            "My Profile": "मेरी प्रोफ़ाइल",
            "My Services": "मेरी सेवाएँ",
            "Service Areas": "सेवा क्षेत्र",
            "Availability": "उपलब्धता",
            "Verification": "सत्यापन",
            "Travel Settings": "यात्रा सेटिंग्स",
            "My Reviews": "मेरी समीक्षाएँ",
            "Need assistance?": "क्या आपको सहायता चाहिए?",
            "We're here to help.": "हम आपकी मदद के लिए हैं।",
            "Sign out": "लॉग आउट",
            "KAAMCONNECT WORKSPACE": "कामकनेक्ट कार्यक्षेत्र",
            "Choose language": "भाषा चुनें",
            "WORKER": "वर्कर",

            "YOUR SKILLS. YOUR OPPORTUNITIES.": "आपके कौशल। आपके अवसर।",
            "Hello,": "नमस्ते,",
            "Your professional workspace starts here. Manage service requests, discover new opportunities, organize your work and grow your local reputation.": "आपका पेशेवर कार्यक्षेत्र यहाँ से शुरू होता है। सेवा अनुरोध प्रबंधित करें, नए अवसर खोजें, अपना काम व्यवस्थित करें और अपनी स्थानीय पहचान बढ़ाएँ।",
            "View Requests": "अनुरोध देखें",
            "Explore Opportunities": "अवसर खोजें",
            "Manage your schedule": "अपना शेड्यूल प्रबंधित करें",
            "Grow your work": "अपने काम को बढ़ाएँ",

            "YOUR WORK AT A GLANCE": "आपका काम एक नज़र में",
            "Keep your work moving": "अपने काम को आगे बढ़ाएँ",
            "Quick access to the most important parts of your professional workspace.": "आपके पेशेवर कार्यक्षेत्र के महत्वपूर्ण हिस्सों तक त्वरित पहुँच।",
            "Review and respond to incoming service requests.": "आने वाले सेवा अनुरोधों की समीक्षा करें और जवाब दें।",
            "Organize customer visits and inspection details.": "ग्राहक मुलाकातों और निरीक्षण विवरणों को व्यवस्थित करें।",
            "Prepare, submit and manage your quotations.": "अपने कोटेशन तैयार करें, जमा करें और प्रबंधित करें।",
            "Keep track of accepted and ongoing work.": "स्वीकृत और जारी काम पर नज़र रखें।",

            "GROW YOUR BUSINESS": "अपना व्यवसाय बढ़ाएँ",
            "Find your next opportunity": "अपना अगला अवसर खोजें",
            "Discover customer-posted work and keep track of opportunities you've shown interest in.": "ग्राहकों द्वारा पोस्ट किए गए काम खोजें और अपनी रुचि वाले अवसरों पर नज़र रखें।",
            "NEW POSSIBILITIES": "नई संभावनाएँ",
            "Let the right work find you.": "सही काम को आप तक पहुँचने दें।",
            "Browse opportunities that match your services, review job details and express interest in work that suits your skills.": "अपनी सेवाओं से मेल खाने वाले अवसर देखें, काम का विवरण पढ़ें और अपने कौशल के अनुसार रुचि दिखाएँ।",
            "Browse opportunities": "अवसर देखें",
            "View my interests": "मेरी रुचियाँ देखें",

            "BUILD YOUR PROFESSIONAL PRESENCE": "अपनी पेशेवर पहचान बनाएँ",
            "Your professional toolkit": "आपके पेशेवर टूल",
            "Keep your profile, services and work preferences up to date.": "अपनी प्रोफ़ाइल, सेवाओं और काम की प्राथमिकताओं को अपडेट रखें।",
            "Professional Profile": "पेशेवर प्रोफ़ाइल",
            "Manage your personal and professional details.": "अपने व्यक्तिगत और पेशेवर विवरण प्रबंधित करें।",
            "Manage your skills and service offerings.": "अपने कौशल और सेवाओं को प्रबंधित करें।",
            "Manage the locations where you work.": "उन क्षेत्रों को प्रबंधित करें जहाँ आप काम करते हैं।",
            "Configure your working days and time slots.": "अपने कार्य दिवस और समय स्लॉट निर्धारित करें।",
            "Manage identity and professional documents.": "पहचान और पेशेवर दस्तावेज़ प्रबंधित करें।",
            "Manage your travel origin and service travel details.": "अपना यात्रा प्रारंभ स्थान और सेवा यात्रा विवरण प्रबंधित करें।",

            "YOUR REPUTATION MATTERS": "आपकी प्रतिष्ठा महत्वपूर्ण है",
            "Every great job builds trust.": "हर अच्छा काम भरोसा बढ़ाता है।",
            "Keep an eye on customer feedback and use reviews to strengthen your professional presence.": "ग्राहकों की प्रतिक्रिया देखें और अपनी पेशेवर पहचान को मज़बूत करें।",
            "View my reviews": "मेरी समीक्षाएँ देखें",
            "YOUR PROFESSIONAL WORKSPACE": "आपका पेशेवर कार्यक्षेत्र",
            "This workspace is part of KaamConnect's worker platform. Its complete functionality and backend integration will be implemented in the dedicated Worker module batches.": "यह कार्यक्षेत्र कामकनेक्ट के वर्कर प्लेटफ़ॉर्म का हिस्सा है। इसकी पूरी सुविधाएँ और बैकएंड एकीकरण वर्कर मॉड्यूल के चरणों में लागू किए जाएँगे।",
            "Back to Overview": "अवलोकन पर वापस जाएँ"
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
                if (!parent || parent.closest("script,style,noscript,select,option")) {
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
            if (translated === undefined) return;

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
            en: "Worker Dashboard | KaamConnect",
            te: "వర్కర్ డాష్‌బోర్డ్ | KaamConnect",
            hi: "वर्कर डैशबोर्ड | KaamConnect"
        };

        document.title = titles[safeLanguage];

        try {
            localStorage.setItem(storageKey, safeLanguage);
        } catch (error) {
            console.warn("Could not save dashboard language.", error);
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        if (!document.body.classList.contains("kc-worker-dashboard")) return;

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

        console.log("KaamConnect worker translations initialized:", savedLanguage);
    });
})();
