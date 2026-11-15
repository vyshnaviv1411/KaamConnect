
/* =========================================================
   KAAMCONNECT - CUSTOMER ACCOUNT TRANSLATIONS
   English | Telugu | Hindi
   Works with customer-i18n.js
   ========================================================= */

(function () {
    "use strict";

    const storageKey = "kaamconnect-language";

    const translations = {
        te: {
            "Account settings": "ఖాతా సెట్టింగ్‌లు",
            "Manage your profile, addresses and preferences in one place.":
                "మీ ప్రొఫైల్, చిరునామాలు మరియు ప్రాధాన్యతలను ఒకే చోట నిర్వహించండి.",
            "CUSTOMER ACCOUNT": "వినియోగదారుల ఖాతా",
            "Personal information": "వ్యక్తిగత సమాచారం",
            "Profile photo": "ప్రొఫైల్ ఫోటో",
            "Saved addresses": "సేవ్ చేసిన చిరునామాలు",
            "Language": "భాష",
            "Notifications": "నోటిఫికేషన్‌లు",
            "Account security": "ఖాతా భద్రత",

            "Keep your contact details up to date.":
                "మీ సంప్రదింపు వివరాలను తాజాగా ఉంచండి.",
            "Full name": "పూర్తి పేరు",
            "Email address": "ఇమెయిల్ చిరునామా",
            "Email address cannot be changed here.":
                "ఇక్కడ ఇమెయిల్ చిరునామాను మార్చలేరు.",
            "Phone number": "ఫోన్ నంబర్",
            "Account role": "ఖాతా పాత్ర",
            "Changes are saved to your KaamConnect account.":
                "మార్పులు మీ KaamConnect ఖాతాలో సేవ్ చేయబడతాయి.",
            "Save changes": "మార్పులను సేవ్ చేయండి",

            "Choose a photo that helps professionals recognize you.":
                "నిపుణులు మిమ్మల్ని గుర్తించడానికి సహాయపడే ఫోటోను ఎంచుకోండి.",
            "Choose photo": "ఫోటోను ఎంచుకోండి",
            "Upload photo": "ఫోటోను అప్‌లోడ్ చేయండి",
            "Remove photo": "ఫోటోను తొలగించండి",
            "JPG, PNG or WEBP. Maximum file size: 5 MB.":
                "JPG, PNG లేదా WEBP. గరిష్ఠ ఫైల్ పరిమాణం: 5 MB.",

            "Manage the places where you need services.":
                "మీకు సేవలు అవసరమైన ప్రదేశాలను నిర్వహించండి.",
            "DEFAULT": "డిఫాల్ట్",
            "Selected location": "ఎంచుకున్న ప్రదేశం",
            "Use for services": "సేవల కోసం ఉపయోగించండి",
            "Edit": "సవరించండి",
            "Make default": "డిఫాల్ట్‌గా చేయండి",
            "Delete": "తొలగించండి",
            "No saved addresses yet": "ఇంకా చిరునామాలు సేవ్ చేయలేదు",
            "Add your home or work address to make booking services easier.":
                "సేవలను బుక్ చేయడం సులభం కావడానికి మీ ఇల్లు లేదా కార్యాలయ చిరునామాను జోడించండి.",

            "Add a new address": "కొత్త చిరునామాను జోడించండి",
            "Edit saved address": "సేవ్ చేసిన చిరునామాను సవరించండి",
            "Clear form": "ఫారమ్‌ను క్లియర్ చేయండి",
            "Address label": "చిరునామా పేరు",
            "Choose label": "పేరును ఎంచుకోండి",
            "Home": "ఇల్లు",
            "Work": "కార్యాలయం",
            "Other": "ఇతర",
            "House / building / street": "ఇంటి / భవనం / వీధి",
            "Flat, building, street": "ఫ్లాట్, భవనం, వీధి",
            "Landmark": "గుర్తింపు స్థలం",
            "Nearby landmark (optional)": "సమీప గుర్తింపు స్థలం (ఐచ్ఛికం)",
            "Locality": "ప్రాంతం",
            "City": "నగరం",
            "State": "రాష్ట్రం",
            "PIN code": "పిన్ కోడ్",
            "6-digit PIN code": "6 అంకెల పిన్ కోడ్",
            "All fields except landmark are required.":
                "గుర్తింపు స్థలం మినహా అన్ని వివరాలు తప్పనిసరి.",
            "Save address": "చిరునామాను సేవ్ చేయండి",
            "Update address": "చిరునామాను నవీకరించండి",

            "Language preference": "భాష ప్రాధాన్యత",
            "Choose your preferred language for the platform.":
                "ప్లాట్‌ఫారమ్ కోసం మీకు నచ్చిన భాషను ఎంచుకోండి.",
            "Preferred language": "ప్రాధాన్య భాష",
            "Save language": "భాషను సేవ్ చేయండి",

            "Notification preferences": "నోటిఫికేషన్ ప్రాధాన్యతలు",
            "Choose which updates you want to receive.":
                "మీరు ఏ అప్‌డేట్‌లను పొందాలనుకుంటున్నారో ఎంచుకోండి.",
            "Booking updates": "బుకింగ్ అప్‌డేట్‌లు",
            "Updates about bookings and service schedules.":
                "బుకింగ్‌లు మరియు సేవల షెడ్యూల్‌ల గురించి అప్‌డేట్‌లు.",
            "Quotation updates": "కోట్ అప్‌డేట్‌లు",
            "New quotations and changes to estimates.":
                "కొత్త కోట్‌లు మరియు అంచనాలలో మార్పులు.",
            "Promotional updates": "ప్రచార అప్‌డేట్‌లు",
            "Offers, announcements and platform news.":
                "ఆఫర్‌లు, ప్రకటనలు మరియు ప్లాట్‌ఫారమ్ వార్తలు.",
            "You can change these preferences anytime.":
                "మీరు ఈ ప్రాధాన్యతలను ఎప్పుడైనా మార్చవచ్చు.",
            "Save preferences": "ప్రాధాన్యతలను సేవ్ చేయండి",

            "Account details": "ఖాతా వివరాలు",
            "Review your account status and information.":
                "మీ ఖాతా స్థితి మరియు సమాచారాన్ని పరిశీలించండి.",
            "Account ID": "ఖాతా ఐడి",
            "Account status": "ఖాతా స్థితి",
            "Account type": "ఖాతా రకం",
            "Deactivate account": "ఖాతాను నిలిపివేయండి",
            "This action requests deactivation of your KaamConnect customer account. You will need your password to continue.":
                "ఈ చర్య మీ KaamConnect వినియోగదారు ఖాతాను నిలిపివేయడానికి అభ్యర్థిస్తుంది. కొనసాగడానికి మీ పాస్‌వర్డ్ అవసరం.",
            "Confirm your password": "మీ పాస్‌వర్డ్‌ను నిర్ధారించండి",
            "Customer": "వినియోగదారు",
            "Account": "ఖాతా",
            "Unavailable": "అందుబాటులో లేదు",
            "0 saved": "0 సేవ్ చేయబడ్డాయి",
            "saved": "సేవ్ చేయబడ్డాయి",

            "Please choose a JPG, PNG or WEBP image.":
                "దయచేసి JPG, PNG లేదా WEBP చిత్రాన్ని ఎంచుకోండి.",
            "The image must be 5 MB or smaller.":
                "చిత్రం 5 MB లేదా అంతకంటే తక్కువ ఉండాలి.",
            "Please enter your password.":
                "దయచేసి మీ పాస్‌వర్డ్‌ను నమోదు చేయండి.",
            "Remove your profile photo?":
                "మీ ప్రొఫైల్ ఫోటోను తొలగించాలా?",
            "Are you sure you want to delete this address?":
                "ఈ చిరునామాను తొలగించాలని మీరు ఖచ్చితంగా అనుకుంటున్నారా?",
            "Are you sure you want to deactivate your KaamConnect account? You will be logged out if the backend successfully deactivates it.":
                "మీ KaamConnect ఖాతాను నిలిపివేయాలనుకుంటున్నారా? బ్యాకెండ్ విజయవంతంగా నిలిపివేస్తే మీరు లాగ్ అవుట్ అవుతారు."
        },

        hi: {
            "Account settings": "खाता सेटिंग्स",
            "Manage your profile, addresses and preferences in one place.":
                "अपनी प्रोफ़ाइल, पते और प्राथमिकताओं को एक ही जगह प्रबंधित करें।",
            "CUSTOMER ACCOUNT": "ग्राहक खाता",
            "Personal information": "व्यक्तिगत जानकारी",
            "Profile photo": "प्रोफ़ाइल फ़ोटो",
            "Saved addresses": "सहेजे गए पते",
            "Language": "भाषा",
            "Notifications": "सूचनाएँ",
            "Account security": "खाता सुरक्षा",

            "Keep your contact details up to date.":
                "अपनी संपर्क जानकारी अपडेट रखें।",
            "Full name": "पूरा नाम",
            "Email address": "ईमेल पता",
            "Email address cannot be changed here.":
                "यहाँ ईमेल पता नहीं बदला जा सकता।",
            "Phone number": "फ़ोन नंबर",
            "Account role": "खाते की भूमिका",
            "Changes are saved to your KaamConnect account.":
                "बदलाव आपके KaamConnect खाते में सहेजे जाते हैं।",
            "Save changes": "बदलाव सहेजें",

            "Choose a photo that helps professionals recognize you.":
                "ऐसी फ़ोटो चुनें जिससे पेशेवर आपको पहचान सकें।",
            "Choose photo": "फ़ोटो चुनें",
            "Upload photo": "फ़ोटो अपलोड करें",
            "Remove photo": "फ़ोटो हटाएँ",
            "JPG, PNG or WEBP. Maximum file size: 5 MB.":
                "JPG, PNG या WEBP। अधिकतम फ़ाइल आकार: 5 MB।",

            "Manage the places where you need services.":
                "उन स्थानों को प्रबंधित करें जहाँ आपको सेवाएँ चाहिए।",
            "DEFAULT": "डिफ़ॉल्ट",
            "Selected location": "चुना गया स्थान",
            "Use for services": "सेवाओं के लिए उपयोग करें",
            "Edit": "संपादित करें",
            "Make default": "डिफ़ॉल्ट बनाएँ",
            "Delete": "हटाएँ",
            "No saved addresses yet": "अभी तक कोई पता सहेजा नहीं गया",
            "Add your home or work address to make booking services easier.":
                "सेवाएँ बुक करना आसान बनाने के लिए अपना घर या कार्यालय का पता जोड़ें।",

            "Add a new address": "नया पता जोड़ें",
            "Edit saved address": "सहेजा गया पता संपादित करें",
            "Clear form": "फ़ॉर्म साफ़ करें",
            "Address label": "पते का नाम",
            "Choose label": "नाम चुनें",
            "Home": "घर",
            "Work": "कार्यालय",
            "Other": "अन्य",
            "House / building / street": "मकान / भवन / सड़क",
            "Flat, building, street": "फ़्लैट, भवन, सड़क",
            "Landmark": "पहचान चिह्न",
            "Nearby landmark (optional)": "पास का पहचान चिह्न (वैकल्पिक)",
            "Locality": "इलाका",
            "City": "शहर",
            "State": "राज्य",
            "PIN code": "पिन कोड",
            "6-digit PIN code": "6 अंकों का पिन कोड",
            "All fields except landmark are required.":
                "पहचान चिह्न को छोड़कर सभी फ़ील्ड आवश्यक हैं।",
            "Save address": "पता सहेजें",
            "Update address": "पता अपडेट करें",

            "Language preference": "भाषा प्राथमिकता",
            "Choose your preferred language for the platform.":
                "प्लेटफ़ॉर्म के लिए अपनी पसंदीदा भाषा चुनें।",
            "Preferred language": "पसंदीदा भाषा",
            "Save language": "भाषा सहेजें",

            "Notification preferences": "सूचना प्राथमिकताएँ",
            "Choose which updates you want to receive.":
                "चुनें कि आप कौन से अपडेट प्राप्त करना चाहते हैं।",
            "Booking updates": "बुकिंग अपडेट",
            "Updates about bookings and service schedules.":
                "बुकिंग और सेवा कार्यक्रमों से जुड़े अपडेट।",
            "Quotation updates": "कोटेशन अपडेट",
            "New quotations and changes to estimates.":
                "नए कोटेशन और अनुमानों में बदलाव।",
            "Promotional updates": "प्रचार संबंधी अपडेट",
            "Offers, announcements and platform news.":
                "ऑफ़र, घोषणाएँ और प्लेटफ़ॉर्म समाचार।",
            "You can change these preferences anytime.":
                "आप इन प्राथमिकताओं को कभी भी बदल सकते हैं।",
            "Save preferences": "प्राथमिकताएँ सहेजें",

            "Account details": "खाते का विवरण",
            "Review your account status and information.":
                "अपने खाते की स्थिति और जानकारी देखें।",
            "Account ID": "खाता आईडी",
            "Account status": "खाते की स्थिति",
            "Account type": "खाते का प्रकार",
            "Deactivate account": "खाता निष्क्रिय करें",
            "This action requests deactivation of your KaamConnect customer account. You will need your password to continue.":
                "यह कार्रवाई आपके KaamConnect ग्राहक खाते को निष्क्रिय करने का अनुरोध करती है। आगे बढ़ने के लिए आपका पासवर्ड आवश्यक होगा।",
            "Confirm your password": "अपना पासवर्ड पुष्टि करें",
            "Customer": "ग्राहक",
            "Account": "खाता",
            "Unavailable": "उपलब्ध नहीं",
            "0 saved": "0 सहेजे गए",
            "saved": "सहेजे गए",

            "Please choose a JPG, PNG or WEBP image.":
                "कृपया JPG, PNG या WEBP छवि चुनें।",
            "The image must be 5 MB or smaller.":
                "छवि 5 MB या उससे छोटी होनी चाहिए।",
            "Please enter your password.":
                "कृपया अपना पासवर्ड दर्ज करें।",
            "Remove your profile photo?":
                "क्या आप अपनी प्रोफ़ाइल फ़ोटो हटाना चाहते हैं?",
            "Are you sure you want to delete this address?":
                "क्या आप वाकई यह पता हटाना चाहते हैं?",
            "Are you sure you want to deactivate your KaamConnect account? You will be logged out if the backend successfully deactivates it.":
                "क्या आप वाकई अपना KaamConnect खाता निष्क्रिय करना चाहते हैं? बैकएंड सफलतापूर्वक निष्क्रिय करने पर आप लॉग आउट हो जाएँगे।"
        }
    };

    const originalTextNodes = [];
    const originalAttributes = [];

    function normalize(value) {
        return value.replace(/\s+/g, " ").trim();
    }

    function captureOriginalContent() {
        const root = document.querySelector(".kc-account-page");

        if (!root) return;

        const walker = document.createTreeWalker(
            root,
            NodeFilter.SHOW_TEXT
        );

        while (walker.nextNode()) {
            const node = walker.currentNode;

            if (normalize(node.nodeValue)) {
                originalTextNodes.push({
                    node: node,
                    original: node.nodeValue
                });
            }
        }

        const attributes = [
            "placeholder",
            "title",
            "aria-label",
            "alt"
        ];

        root.querySelectorAll("*").forEach(element => {
            attributes.forEach(attribute => {
                if (element.hasAttribute(attribute)) {
                    originalAttributes.push({
                        element: element,
                        attribute: attribute,
                        original: element.getAttribute(attribute)
                    });
                }
            });
        });
    }

    function translateText(language) {
        const dictionary = translations[language] || {};

        originalTextNodes.forEach(item => {
            const original = item.original;
            const key = normalize(original);
            const translated = dictionary[key];

            if (translated === undefined) return;

            const leading = (original.match(/^\s*/) || [""])[0];
            const trailing = (original.match(/\s*$/) || [""])[0];

            item.node.nodeValue = leading + translated + trailing;
        });

        originalAttributes.forEach(item => {
            const key = normalize(item.original);
            const translated = dictionary[key];

            if (translated !== undefined) {
                item.element.setAttribute(
                    item.attribute,
                    translated
                );
            }
        });
    }

	function getLanguage() {
	    let language = "en";

	    try {
	        language = localStorage.getItem(storageKey) || "en";
	    } catch (error) {
	        console.warn("Unable to read saved language.", error);
	    }

	    return ["en", "te", "hi"].includes(language)
	        ? language
	        : "en";
	}
    function applyLanguage(language) {
        const safeLanguage = ["en", "te", "hi"].includes(language)
            ? language
            : "en";

        originalTextNodes.forEach(item => {
            item.node.nodeValue = item.original;
        });

        originalAttributes.forEach(item => {
            item.element.setAttribute(
                item.attribute,
                item.original
            );
        });

        translateText(safeLanguage);

        document.documentElement.lang = safeLanguage;

        try {
            localStorage.setItem(storageKey, safeLanguage);
        } catch (error) {
            console.warn("Unable to save language.", error);
        }
    }

    function translateDynamicText(text) {
        const language = getLanguage();
        const dictionary = translations[language] || {};

        return dictionary[text] || text;
    }

    function initialize() {
        if (!document.querySelector(".kc-account-page")) return;

        captureOriginalContent();
        applyLanguage(getLanguage());

        const dashboardSelector =
            document.getElementById("kcLanguageSelect");

        if (dashboardSelector) {
            dashboardSelector.addEventListener("change", function () {
                applyLanguage(this.value);
            });
        }

		const accountSelector =
		    document.getElementById("kcLanguage");

		if (accountSelector) {
		    accountSelector.addEventListener("change", function () {

		        const languageMap = {
		            ENGLISH: "en",
		            TELUGU: "te",
		            HINDI: "hi"
		        };

		        applyLanguage(languageMap[this.value] || "en");
		    });
		}
        window.addEventListener("storage", function (event) {
            if (event.key === storageKey) {
                applyLanguage(event.newValue || "en");
            }
        });

        window.kcTranslateAccountText = translateDynamicText;

        console.log("KaamConnect account translations initialized.");
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initialize);
    } else {
        initialize();
    }

})();
