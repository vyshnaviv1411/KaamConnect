/* =========================================================
   KAAMCONNECT — MULTILINGUAL LANGUAGE SYSTEM

   Supported languages:
   1. English
   2. Telugu
   3. Hindi

   Features:
   - Instant language switching
   - Saves language preference
   - Restores original English before switching
   - Updates browser language attribute
   - Updates page title
   ========================================================= */

(function () {

    "use strict";


    /* =====================================================
       1. TRANSLATION DICTIONARY
       ===================================================== */

    const translations = {

        /* ================= TELUGU ================= */

        te: {

            "LOCAL SKILLS. REAL CONNECTIONS.": "స్థానిక నైపుణ్యాలు. నిజమైన అనుబంధాలు.",
            "Explore Services": "సేవలను చూడండి",
            "How It Works": "ఇది ఎలా పనిచేస్తుంది",
            "Why Us": "మమ్మల్ని ఎందుకు ఎంచుకోవాలి",
            "Log in": "లాగిన్",
            "Join KaamConnect": "కామ్‌కనెక్ట్‌లో చేరండి",

            "SKILLED HANDS. STRONGER COMMUNITIES.": "నైపుణ్యం గల చేతులు. బలమైన సమాజాలు.",
            "Good work deserves": "మంచి పనికి తగినవి",
            "good connections.": "మంచి అనుబంధాలు.",

            "From fixing a leaking tap to bringing a new home to life, find skilled local professionals you can connect with. Or turn your skills into new opportunities.": "కుళాయి మరమ్మతు నుంచి కొత్త ఇంటిని అందంగా తీర్చిదిద్దడం వరకు, మీ ప్రాంతంలోని నైపుణ్యం గల నిపుణులను కనుగొనండి. లేదా మీ నైపుణ్యాలను కొత్త అవకాశాలుగా మార్చుకోండి.",

            "Find a professional": "నిపుణుడిని కనుగొనండి",
            "I'm a skilled worker": "నేను నైపుణ్యం గల కార్మికుడిని",
            "Built on trust, transparency and respect for skilled work.": "నమ్మకం, పారదర్శకత, నైపుణ్య పనికి గౌరవం మా పునాది.",

            "SKILLED WORK. REAL VALUE.": "నైపుణ్యమైన పని. నిజమైన విలువ.",
            "Every skill has a place.": "ప్రతి నైపుణ్యానికీ ఒక స్థానం ఉంది.",
            "Verified professionals": "ధృవీకరించిన నిపుణులు",
            "Trust starts with transparency": "పారదర్శకతతోనే నమ్మకం మొదలవుతుంది",
            "Skills meet opportunity": "నైపుణ్యాలకు అవకాశాలు కలుస్తాయి",
            "More connections. More possibilities.": "మరిన్ని అనుబంధాలు. మరిన్ని అవకాశాలు.",

            "A PLATFORM FOR EVERYDAY WORK": "రోజువారీ పనుల కోసం ఒక వేదిక",
            "Because finding the right person should be easier, and finding work should be fairer.": "సరైన వ్యక్తిని కనుగొనడం సులభంగా ఉండాలి; పని పొందడం న్యాయంగా ఉండాలి.",

            "WHAT DO YOU NEED DONE?": "మీకు ఏ పని చేయించాలి?",
            "The right skill.": "సరైన నైపుణ్యం.",
            "Right when you need it.": "మీకు అవసరమైనప్పుడే.",
            "Explore everyday services provided by skilled professionals in your local community.": "మీ ప్రాంతంలోని నైపుణ్యం గల నిపుణులు అందించే రోజువారీ సేవలను చూడండి.",

            "Plumbing": "ప్లంబింగ్",
            "Leaks, fittings and repairs": "లీకులు, ఫిట్టింగులు, మరమ్మతులు",

            "Electrical": "ఎలక్ట్రికల్ పనులు",
            "Wiring, lights and fixtures": "వైరింగ్, లైట్లు, ఫిట్టింగులు",

            "House Cleaning": "ఇంటి శుభ్రత",
            "Everyday and deep cleaning": "రోజువారీ మరియు పూర్తిస్థాయి శుభ్రత",

            "Painting": "పెయింటింగ్",
            "Walls, finishes and refreshes": "గోడలు, ఫినిషింగ్, కొత్త రూపు",

            "Vehicle Repair": "వాహన మరమ్మతులు",
            "Maintenance and mechanics": "నిర్వహణ మరియు మెకానిక్ పనులు",

            "Kitchen Work": "వంటగది పనులు",
            "Installations and repairs": "అమరికలు మరియు మరమ్మతులు",

            "Carpentry": "వడ్రంగి పనులు",
            "Furniture and woodwork": "ఫర్నిచర్ మరియు చెక్క పనులు",

            "And more": "ఇంకా ఎన్నో",
            "Discover other local skills": "ఇతర స్థానిక నైపుణ్యాలను కనుగొనండి",
            "Available service categories will depend on your location.": "మీ ప్రాంతాన్ని బట్టి అందుబాటులో ఉన్న సేవలు మారవచ్చు.",

            "SIMPLE BY DESIGN": "సరళమైన విధానం",
            "Different needs.": "అవసరాలు వేర్వేరు.",
            "One connection.": "అనుబంధం ఒక్కటే.",
            "Whether you're looking for help or looking for work, getting started is straightforward.": "మీకు సహాయం కావాలన్నా, పని కావాలన్నా, ప్రారంభించడం సులభం.",

            "FOR CUSTOMERS": "వినియోగదారుల కోసం",
            "Find the help you need.": "మీకు కావాల్సిన సహాయాన్ని పొందండి.",

            "Discover suitable professionals, understand inspection and travel charges before booking, and discuss the actual work before approving a quotation.": "తగిన నిపుణులను కనుగొనండి. బుకింగ్‌కు ముందే తనిఖీ మరియు ప్రయాణ ఛార్జీలను తెలుసుకోండి. కోట్‌ను ఆమోదించే ముందు పని వివరాలను చర్చించండి.",

            "Explore local professionals": "స్థానిక నిపుణులను చూడండి",
            "Understand fees before booking": "బుకింగ్‌కు ముందు ఛార్జీలను తెలుసుకోండి",
            "Review and decide on quotations": "కోట్‌ను పరిశీలించి నిర్ణయం తీసుకోండి",
            "Get started as a customer": "వినియోగదారుగా ప్రారంభించండి",

            "FOR WORKERS": "కార్మికుల కోసం",
            "Let your skills find work.": "మీ నైపుణ్యాలకు పనిని అందుకోండి.",

            "Create your professional profile, share your experience, and discover nearby opportunities that match the skills you offer.": "మీ వృత్తిపరమైన ప్రొఫైల్‌ను రూపొందించండి, అనుభవాన్ని పంచుకోండి, మీ నైపుణ్యాలకు సరిపోయే సమీప అవకాశాలను కనుగొనండి.",

            "Showcase your skills and experience": "మీ నైపుణ్యాలు, అనుభవాన్ని చూపించండి",
            "Discover nearby job opportunities": "సమీపంలోని పని అవకాశాలను కనుగొనండి",
            "Connect with potential customers": "కొత్త వినియోగదారులతో అనుసంధానమవండి",
            "Join as a skilled worker": "నైపుణ్యం గల కార్మికుడిగా చేరండి",

            "BUILT AROUND FAIRNESS": "న్యాయబద్ధతే మా పునాది",
            "Good work starts with": "మంచి పని మొదలవుతుంది",
            "clear expectations.": "స్పష్టమైన అంచనాలతో.",

            "A job is more than a photo and an estimated price. The actual work, materials and effort become clear when a professional inspects it in person.": "ఒక పని ఫోటో లేదా అంచనా ధరతో మాత్రమే నిర్ణయించబడదు. నిపుణుడు ప్రత్యక్షంగా పరిశీలించినప్పుడు అసలు పని, అవసరమైన సామగ్రి, శ్రమ స్పష్టమవుతాయి.",

            "Understand the process": "విధానాన్ని తెలుసుకోండి",

            "Professional verification": "నిపుణుల ధృవీకరణ",

            "Identity and skill information can be reviewed through the platform's verification process.": "ఈ వేదికలోని ధృవీకరణ విధానం ద్వారా గుర్తింపు మరియు నైపుణ్య వివరాలను పరిశీలించవచ్చు.",

            "Inspection fees explained upfront": "తనిఖీ ఛార్జీలు ముందుగానే స్పష్టం",

            "Customers can see applicable inspection and travel charges before confirming an inspection booking.": "తనిఖీ బుకింగ్‌ను నిర్ధారించే ముందు వర్తించే తనిఖీ మరియు ప్రయాణ ఛార్జీలను వినియోగదారులు చూడవచ్చు.",

            "Detailed quotations": "వివరమైన ఖర్చు అంచనా",

            "Review labour, materials and additional charges before deciding whether to approve the proposed work.": "పనిని ఆమోదించాలా వద్దా నిర్ణయించే ముందు కూలీ, సామగ్రి మరియు అదనపు ఛార్జీలను పరిశీలించండి.",

            "Completion confirmation": "పని పూర్తయిన నిర్ధారణ",

            "A completion OTP helps confirm that the customer has acknowledged the finished work.": "పని పూర్తయిందని వినియోగదారు నిర్ధారించడానికి OTP ఉపయోగపడుతుంది.",

            "YOUR NEXT CONNECTION STARTS HERE": "మీ తదుపరి అనుబంధం ఇక్కడే మొదలవుతుంది",
            "Skills create possibilities.": "నైపుణ్యాలు అవకాశాలను సృష్టిస్తాయి.",
            "Connections make them happen.": "అనుబంధాలు వాటిని నిజం చేస్తాయి.",

            "Find the right professional for your work, or take the next step in your skilled-work journey.": "మీ పనికి సరైన నిపుణుడిని కనుగొనండి లేదా మీ నైపుణ్య ప్రయాణంలో తదుపరి అడుగు వేయండి.",

            "Get started": "ప్రారంభించండి",
            "Already a member? Log in": "ఇప్పటికే సభ్యులా? లాగిన్ అవ్వండి",

            "Connecting people who need a helping hand with skilled professionals who make everyday work possible.": "సహాయం అవసరమైన వారిని రోజువారీ పనులను సాధ్యం చేసే నైపుణ్యం గల నిపుణులతో కలుపుతున్నాం.",

            "Explore": "అన్వేషించండి",
            "Services": "సేవలు",
            "How it works": "ఇది ఎలా పనిచేస్తుంది",
            "Why KaamConnect": "కామ్‌కనెక్ట్ ఎందుకు",
            "Join as a worker": "కార్మికుడిగా చేరండి",
            "Our promise": "మా హామీ",

            "Fair opportunities. Clear communication. Respect for skilled work.": "న్యాయమైన అవకాశాలు. స్పష్టమైన సంభాషణ. నైపుణ్య పనికి గౌరవం.",

            "Built around people and the work they do.": "వ్యక్తులు మరియు వారి పనికి ప్రాధాన్యతనిస్తూ రూపొందించబడింది.",

            "Choose language": "భాషను ఎంచుకోండి"

        },


        /* ================= HINDI ================= */

        hi: {

            "LOCAL SKILLS. REAL CONNECTIONS.": "स्थानीय कौशल। सच्चे जुड़ाव।",
            "Explore Services": "सेवाएँ देखें",
            "How It Works": "यह कैसे काम करता है",
            "Why Us": "हमें क्यों चुनें",
            "Log in": "लॉग इन",
            "Join KaamConnect": "कामकनेक्ट से जुड़ें",

            "SKILLED HANDS. STRONGER COMMUNITIES.": "कुशल हाथ। मजबूत समुदाय।",
            "Good work deserves": "अच्छे काम को मिलना चाहिए",
            "good connections.": "अच्छे अवसर और जुड़ाव।",

            "From fixing a leaking tap to bringing a new home to life, find skilled local professionals you can connect with. Or turn your skills into new opportunities.": "टपकते नल की मरम्मत से लेकर नए घर को संवारने तक, अपने इलाके के कुशल पेशेवरों से जुड़ें। या अपने हुनर को नए काम के अवसरों में बदलें।",

            "Find a professional": "पेशेवर खोजें",
            "I'm a skilled worker": "मैं एक कुशल कारीगर हूँ",
            "Built on trust, transparency and respect for skilled work.": "भरोसे, पारदर्शिता और कुशल काम के सम्मान पर आधारित।",

            "SKILLED WORK. REAL VALUE.": "कुशल काम। असली मूल्य।",
            "Every skill has a place.": "हर हुनर की अपनी जगह है।",
            "Verified professionals": "सत्यापित पेशेवर",
            "Trust starts with transparency": "भरोसे की शुरुआत पारदर्शिता से होती है",
            "Skills meet opportunity": "हुनर को मिलता है अवसर",
            "More connections. More possibilities.": "जुड़ाव बढ़ें। संभावनाएँ बढ़ें।",

            "A PLATFORM FOR EVERYDAY WORK": "रोज़मर्रा के कामों के लिए एक मंच",
            "Because finding the right person should be easier, and finding work should be fairer.": "सही व्यक्ति ढूँढना आसान होना चाहिए और काम मिलना अधिक निष्पक्ष।",

            "WHAT DO YOU NEED DONE?": "आपको कौन-सा काम करवाना है?",
            "The right skill.": "सही हुनर।",
            "Right when you need it.": "ठीक तभी, जब आपको ज़रूरत हो।",
            "Explore everyday services provided by skilled professionals in your local community.": "अपने इलाके के कुशल पेशेवरों द्वारा दी जाने वाली रोज़मर्रा की सेवाएँ देखें।",

            "Plumbing": "प्लंबिंग",
            "Leaks, fittings and repairs": "लीकेज, फिटिंग और मरम्मत",

            "Electrical": "इलेक्ट्रिकल काम",
            "Wiring, lights and fixtures": "वायरिंग, लाइट और फिटिंग",

            "House Cleaning": "घर की सफ़ाई",
            "Everyday and deep cleaning": "रोज़ाना और गहरी सफ़ाई",

            "Painting": "पेंटिंग",
            "Walls, finishes and refreshes": "दीवारें, फिनिशिंग और नया रूप",

            "Vehicle Repair": "वाहन मरम्मत",
            "Maintenance and mechanics": "देखभाल और मैकेनिक का काम",

            "Kitchen Work": "रसोई का काम",
            "Installations and repairs": "इंस्टॉलेशन और मरम्मत",

            "Carpentry": "बढ़ई का काम",
            "Furniture and woodwork": "फर्नीचर और लकड़ी का काम",

            "And more": "और भी बहुत कुछ",
            "Discover other local skills": "अन्य स्थानीय सेवाएँ देखें",
            "Available service categories will depend on your location.": "उपलब्ध सेवाएँ आपके इलाके पर निर्भर करेंगी।",

            "SIMPLE BY DESIGN": "सरल शुरुआत",
            "Different needs.": "ज़रूरतें अलग-अलग।",
            "One connection.": "जुड़ाव एक।",
            "Whether you're looking for help or looking for work, getting started is straightforward.": "आपको मदद चाहिए या काम, शुरुआत करना आसान है।",

            "FOR CUSTOMERS": "ग्राहकों के लिए",
            "Find the help you need.": "अपनी ज़रूरत की मदद पाएँ।",

            "Discover suitable professionals, understand inspection and travel charges before booking, and discuss the actual work before approving a quotation.": "उपयुक्त पेशेवर खोजें, बुकिंग से पहले निरीक्षण और यात्रा शुल्क जानें, और कोटेशन मंज़ूर करने से पहले काम पर चर्चा करें।",

            "Explore local professionals": "स्थानीय पेशेवर देखें",
            "Understand fees before booking": "बुकिंग से पहले शुल्क जानें",
            "Review and decide on quotations": "कोटेशन देखकर निर्णय लें",
            "Get started as a customer": "ग्राहक के रूप में शुरुआत करें",

            "FOR WORKERS": "कारीगरों के लिए",
            "Let your skills find work.": "अपने हुनर से काम पाएँ।",

            "Create your professional profile, share your experience, and discover nearby opportunities that match the skills you offer.": "अपनी पेशेवर प्रोफ़ाइल बनाएँ, अनुभव साझा करें और अपने हुनर के अनुसार आसपास के काम खोजें।",

            "Showcase your skills and experience": "अपना हुनर और अनुभव दिखाएँ",
            "Discover nearby job opportunities": "आसपास काम के अवसर खोजें",
            "Connect with potential customers": "संभावित ग्राहकों से जुड़ें",
            "Join as a skilled worker": "कुशल कारीगर के रूप में जुड़ें",

            "BUILT AROUND FAIRNESS": "निष्पक्षता को ध्यान में रखकर",
            "Good work starts with": "अच्छे काम की शुरुआत होती है",
            "clear expectations.": "स्पष्ट अपेक्षाओं से।",

            "A job is more than a photo and an estimated price. The actual work, materials and effort become clear when a professional inspects it in person.": "किसी काम का आकलन सिर्फ़ तस्वीर और अनुमानित कीमत से नहीं हो सकता। पेशेवर के मौके पर निरीक्षण करने पर असली काम, सामग्री और मेहनत स्पष्ट होती है।",

            "Understand the process": "प्रक्रिया समझें",

            "Professional verification": "पेशेवर का सत्यापन",

            "Identity and skill information can be reviewed through the platform's verification process.": "प्लेटफ़ॉर्म की सत्यापन प्रक्रिया में पहचान और कौशल की जानकारी की जाँच की जा सकती है।",

            "Inspection fees explained upfront": "निरीक्षण शुल्क पहले से स्पष्ट",

            "Customers can see applicable inspection and travel charges before confirming an inspection booking.": "निरीक्षण बुकिंग की पुष्टि से पहले ग्राहक लागू निरीक्षण और यात्रा शुल्क देख सकते हैं।",

            "Detailed quotations": "विस्तृत कोटेशन",

            "Review labour, materials and additional charges before deciding whether to approve the proposed work.": "काम मंज़ूर करने से पहले मज़दूरी, सामग्री और अतिरिक्त शुल्क देखें।",

            "Completion confirmation": "काम पूरा होने की पुष्टि",

            "A completion OTP helps confirm that the customer has acknowledged the finished work.": "काम पूरा होने की ग्राहक की पुष्टि के लिए OTP का उपयोग किया जाता है।",

            "YOUR NEXT CONNECTION STARTS HERE": "आपका अगला जुड़ाव यहीं से शुरू होता है",
            "Skills create possibilities.": "हुनर संभावनाएँ बनाता है।",
            "Connections make them happen.": "जुड़ाव उन्हें साकार करते हैं।",

            "Find the right professional for your work, or take the next step in your skilled-work journey.": "अपने काम के लिए सही पेशेवर खोजें या अपने हुनर के सफ़र में अगला कदम बढ़ाएँ।",

            "Get started": "शुरू करें",
            "Already a member? Log in": "पहले से सदस्य हैं? लॉग इन करें",

            "Connecting people who need a helping hand with skilled professionals who make everyday work possible.": "मदद चाहने वाले लोगों को उन कुशल पेशेवरों से जोड़ना जो रोज़मर्रा के काम आसान बनाते हैं।",

            "Explore": "जानें",
            "Services": "सेवाएँ",
            "How it works": "यह कैसे काम करता है",
            "Why KaamConnect": "कामकनेक्ट क्यों",
            "Join as a worker": "कारीगर के रूप में जुड़ें",
            "Our promise": "हमारा वादा",

            "Fair opportunities. Clear communication. Respect for skilled work.": "निष्पक्ष अवसर। स्पष्ट बातचीत। कुशल काम का सम्मान।",

            "Built around people and the work they do.": "लोगों और उनके काम को केंद्र में रखकर बनाया गया।",

            "Choose language": "भाषा चुनें"

        }

    };


    /* =====================================================
       2. LANGUAGE CONFIGURATION
       ===================================================== */

    const languageNames = {
        en: "English",
        te: "తెలుగు",
        hi: "हिन्दी"
    };

    const storageKey = "kaamconnect-language";


    /* =====================================================
       3. TEXT NORMALIZATION
       ===================================================== */

    function normalize(value) {

        return value
            .replace(/\s+/g, " ")
            .trim();

    }


    /* =====================================================
       4. TRANSLATE VISIBLE TEXT
       ===================================================== */

    function translateTextNodes(language) {

        const dictionary = translations[language] || {};

        const walker = document.createTreeWalker(

            document.body,

            NodeFilter.SHOW_TEXT,

            {

                acceptNode: function (node) {

                    const parent = node.parentElement;

                    if (
                        !parent ||
                        parent.closest(
                            "script, style, noscript, select, option"
                        )
                    ) {

                        return NodeFilter.FILTER_REJECT;

                    }

                    return NodeFilter.FILTER_ACCEPT;

                }

            }

        );


        const nodes = [];

        while (walker.nextNode()) {

            nodes.push(walker.currentNode);

        }


        nodes.forEach(function (node) {

            const original = normalize(node.nodeValue);

            if (!original) {
                return;
            }

            const replacement = dictionary[original];

            if (replacement === undefined) {
                return;
            }

            const leading =
                (node.nodeValue.match(/^\s*/) || [""])[0];

            const trailing =
                (node.nodeValue.match(/\s*$/) || [""])[0];

            node.nodeValue =
                leading + replacement + trailing;

        });

    }


    /* =====================================================
       5. APPLY SELECTED LANGUAGE
       ===================================================== */

    function applyLanguage(language) {

        const safeLanguage =
            ["en", "te", "hi"].includes(language)
                ? language
                : "en";


        // Update the HTML language attribute.
        document.documentElement.lang = safeLanguage;

        document.documentElement.dataset.language =
            safeLanguage;


        // Update dropdown selection.
        const selector =
            document.getElementById("kcLanguageSelect");

        if (selector) {

            selector.value = safeLanguage;

        }


        // Restore original English text before translating again.
        if (window.__kcEnglishTextNodes) {

            window.__kcEnglishTextNodes.forEach(function (item) {

                item.node.nodeValue = item.value;

            });

        }


        // Apply selected language.
        translateTextNodes(safeLanguage);


        // Update accessible language label.
        const selectorLabel =
            document.querySelector(
                'label[for="kcLanguageSelect"]'
            );

        if (selectorLabel) {

            selectorLabel.textContent =
                safeLanguage === "te"
                    ? "భాషను ఎంచుకోండి"
                    : safeLanguage === "hi"
                        ? "भाषा चुनें"
                        : "Choose language";

        }


        // Update browser tab title.
        const pageTitles = {

            en: "Find Skilled Local Professionals | KaamConnect",

            te: "నైపుణ్యం గల స్థానిక నిపుణులను కనుగొనండి | KaamConnect",

            hi: "स्थानीय कुशल पेशेवर खोजें | KaamConnect"

        };

        document.title = pageTitles[safeLanguage];


        // Save language preference.
        try {

            localStorage.setItem(
                storageKey,
                safeLanguage
            );

        } catch (error) {

            console.warn(
                "Could not save language preference.",
                error
            );

        }

    }


    /* =====================================================
       6. INITIALIZE LANGUAGE SYSTEM
       ===================================================== */

    document.addEventListener(
        "DOMContentLoaded",
        function () {


            // Store original English text nodes.
            const walker = document.createTreeWalker(

                document.body,

                NodeFilter.SHOW_TEXT

            );


            const originals = [];

            while (walker.nextNode()) {

                const node = walker.currentNode;

                if (
                    normalize(node.nodeValue) &&
                    node.parentElement &&
                    !node.parentElement.closest(
                        "script, style, noscript, select, option"
                    )
                ) {

                    originals.push({

                        node: node,

                        value: node.nodeValue

                    });

                }

            }


            window.__kcEnglishTextNodes = originals;


            // Listen for language selection.
            const selector =
                document.getElementById("kcLanguageSelect");


            if (selector) {

                selector.addEventListener(
                    "change",
                    function () {

                        applyLanguage(selector.value);

                    }
                );

            }


            // Read previously selected language.
            let savedLanguage = "en";

            try {

                savedLanguage =
                    localStorage.getItem(storageKey) || "en";

            } catch (error) {

                savedLanguage = "en";

            }


            // Apply saved language when page loads.
            applyLanguage(savedLanguage);


            console.log(
                "KaamConnect multilingual system initialized:",
                savedLanguage
            );

        }

    );

})();