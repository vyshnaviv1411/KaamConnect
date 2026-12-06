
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
            "MARKETPLACE ACTIVITY": "మార్కెట్‌ప్లేస్ కార్యకలాపాలు",
            "Service and trust signals": "సేవలు మరియు నమ్మక సూచనలు",
            "Live workload, verification queues, and marketplace activity.": "ప్రస్తుత పనిభారం, ధృవీకరణ క్యూలు మరియు మార్కెట్‌ప్లేస్ కార్యకలాపాలు.",
            "Total bookings": "మొత్తం బుకింగ్‌లు",
            "All booking requests": "అన్ని బుకింగ్ అభ్యర్థనలు",
            "Completed bookings": "పూర్తయిన బుకింగ్‌లు",
            "Bookings marked complete": "పూర్తయినట్లు గుర్తించిన బుకింగ్‌లు",
            "Booking requests": "బుకింగ్ అభ్యర్థనలు",
            "Awaiting worker response": "వర్కర్ స్పందన కోసం వేచి ఉన్నాయి",
            "Inspections": "తనిఖీలు",
            "Quotations": "కోట్‌లు",
            "Active jobs": "ప్రస్తుత పనులు",
            "Work in progress or awaiting completion": "పని కొనసాగుతోంది లేదా పూర్తి కావడానికి వేచి ఉంది",
            "Completed jobs": "పూర్తయిన పనులు",
            "Jobs marked completed": "పూర్తయినట్లు గుర్తించిన పనులు",
            "Open opportunities": "తెరిచి ఉన్న అవకాశాలు",
            "Customer-posted jobs awaiting a worker": "వర్కర్ కోసం వేచి ఉన్న కస్టమర్ పోస్ట్ చేసిన పనులు",
            "Open complaints": "పెండింగ్ ఫిర్యాదులు",
            "Complaints awaiting review": "సమీక్ష కోసం వేచి ఉన్న ఫిర్యాదులు",
            "Pending identity checks": "పెండింగ్ గుర్తింపు తనిఖీలు",
            "Worker identity reviews": "వర్కర్ గుర్తింపు సమీక్షలు",
            "Pending skill checks": "పెండింగ్ నైపుణ్య తనిఖీలు",
            "Worker qualification reviews": "వర్కర్ అర్హత సమీక్షలు",
            "Travel-origin requests": "ప్రయాణ ప్రారంభ స్థానం అభ్యర్థనలు",
            "Awaiting admin decision": "అడ్మిన్ నిర్ణయం కోసం వేచి ఉన్నాయి",
            "Support requests": "సహాయ అభ్యర్థనలు",
            "Reviews": "సమీక్షలు",
            "Customer reviews submitted": "కస్టమర్ సమర్పించిన సమీక్షలు",
            "DATA & INSIGHTS": "డేటా మరియు విశ్లేషణలు",
            "Understand your platform": "మీ ప్లాట్‌ఫారమ్‌ను అర్థం చేసుకోండి",
            "A visual breakdown of the KaamConnect community and account health.": "కామ్‌కనెక్ట్ కమ్యూనిటీ మరియు ఖాతా స్థితి యొక్క దృశ్య అవలోకనం.",
            "Live account data": "ప్రస్తుత ఖాతా డేటా",
            "COMMUNITY COMPOSITION": "కమ్యూనిటీ నిర్మాణం",
            "Who uses KaamConnect?": "KaamConnect‌ను ఎవరు ఉపయోగిస్తున్నారు?",
            "Admins": "అడ్మిన్లు",
            "ACCOUNT DISTRIBUTION": "ఖాతాల పంపిణీ",
            "Account health": "ఖాతా స్థితి",
            "Accounts classified": "వర్గీకరించిన ఖాతాలు",
            "ADMIN QUEUE": "అడ్మిన్ క్యూ",
            "Items requiring attention": "శ్రద్ధ అవసరమైన అంశాలు",
            "Prioritized review queues based on current platform records.": "ప్రస్తుత ప్లాట్‌ఫారమ్ రికార్డుల ఆధారంగా ప్రాధాన్యత క్రమంలోని సమీక్ష క్యూ.",
            "Identity reviews": "గుర్తింపు సమీక్షలు",
            "Skill reviews": "నైపుణ్య సమీక్షలు",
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
            "Back to Control Center": "నియంత్రణ కేంద్రానికి తిరిగి వెళ్లండి",
            "Customer accounts": "కస్టమర్ ఖాతాలు",
            "Worker accounts": "వర్కర్ ఖాతాలు",
            "Search customers": "కస్టమర్లను వెతకండి",
            "Search workers": "వర్కర్లను వెతకండి",
            "Account status": "ఖాతా స్థితి",
            "All statuses": "అన్ని స్థితులు",
            "Any status": "ఏ స్థితి అయినా",
            "Identity": "గుర్తింపు",
            "Skills": "నైపుణ్యాలు",
            "Search": "శోధించండి",
            "Previous": "మునుపటి",
            "Next": "తదుపరి",
            "Details": "వివరాలు",
            "No customers found": "కస్టమర్లు కనబడలేదు",
            "No workers found": "వర్కర్లు కనబడలేదు",
            "Customer details": "కస్టమర్ వివరాలు",
            "Worker details": "వర్కర్ వివరాలు",
            "Account actions": "ఖాతా చర్యలు",
            "Account history": "ఖాతా చరిత్ర",
            "Verification history": "ధృవీకరణ చరిత్ర",
            "Qualifications": "అర్హతలు",
            "Request reverification": "మళ్లీ ధృవీకరణ కోరండి",
            "Identity review queue": "గుర్తింపు సమీక్ష క్యూలు",
            "Skill certificate review queue": "నైపుణ్య ధృవీకరణ పత్రాల సమీక్ష క్యూలు",
            "Secure preview": "సురక్షిత ప్రివ్యూ",
            "Download": "డౌన్‌లోడ్",
            "Review reason": "సమీక్ష కారణం",
            "Approve": "ఆమోదించండి",
            "Reject": "తిరస్కరించండి",
            "No pending documents": "పెండింగ్ పత్రాలు లేవు",
            "Service categories": "సేవా వర్గాలు",
            "New category": "కొత్త వర్గం",
            "Category name": "వర్గం పేరు",
            "Description": "వివరణ",
            "Create category": "వర్గాన్ని సృష్టించండి",
            "Specialisations": "ప్రత్యేకతలు",
            "Add specialisation": "ప్రత్యేకతను జోడించండి",
            "Inspection fee configuration": "తనిఖీ రుసుము అమరిక",
            "Default inspection fees": "డిఫాల్ట్ తనిఖీ రుసుములు",
            "Base inspection fee": "ప్రాథమిక తనిఖీ రుసుము",
            "Travel charge per kilometre": "ప్రతి కిలోమీటరుకు ప్రయాణ ఛార్జీ",
            "Minimum inspection fee": "కనిష్ఠ తనిఖీ రుసుము",
            "Maximum inspection fee": "గరిష్ఠ తనిఖీ రుసుము",
            "Save global configuration": "గ్లోబల్ అమరికను భద్రపరచండి",
            "Fees by service category": "సేవా వర్గం వారీ రుసుములు",
            "Complaint management": "ఫిర్యాదుల నిర్వహణ",
            "Filter status": "స్థితి వడపోత",
            "Apply filter": "వడపోతను వర్తింపజేయండి",
            "No complaints found": "ఫిర్యాదులు కనబడలేదు",
            "Complaint details": "ఫిర్యాదు వివరాలు",
            "New status": "కొత్త స్థితి",
            "Resolution notes": "పరిష్కార గమనికలు",
            "Save complaint update": "ఫిర్యాదు నవీకరణను భద్రపరచండి",
            "Administrator profile": "నిర్వాహక ప్రొఫైల్",
            "Full name": "పూర్తి పేరు",
            "Phone number": "ఫోన్ నంబర్",
            "Save profile": "ప్రొఫైల్‌ను భద్రపరచండి",
            "Active": "క్రియాశీలం",
            "Inactive": "నిష్క్రియం",
            "Blocked": "నిరోధించబడింది",
            "Pending": "పెండింగ్",
            "Verified": "ధృవీకరించబడింది",
            "Rejected": "తిరస్కరించబడింది",
            "Not submitted": "సమర్పించబడలేదు",
            "Open": "తెరిచి ఉంది",
            "Under review": "సమీక్షలో ఉంది",
            "Resolved": "పరిష్కరించబడింది",
            "Page": "పేజీ",
            "of": "లో",
            "Name, email or phone": "పేరు, ఇమెయిల్ లేదా ఫోన్",
            "Reason for approval": "ఆమోదానికి కారణం",
            "Reason for rejection": "తిరస్కరణకు కారణం",
            "Apply this account status action?": "ఈ ఖాతా స్థితి చర్యను వర్తింపజేయాలా?",
            "Approve this verification document?": "ఈ ధృవీకరణ పత్రాన్ని ఆమోదించాలా?",
            "Reject this verification document?": "ఈ ధృవీకరణ పత్రాన్ని తిరస్కరించాలా?",
            "Request identity reverification?": "గుర్తింపును మళ్లీ ధృవీకరించమని కోరాలా?",
            "Request skill reverification?": "నైపుణ్యాలను మళ్లీ ధృవీకరించమని కోరాలా?",
            "Save the global inspection fee configuration?": "గ్లోబల్ తనిఖీ రుసుము అమరికను భద్రపరచాలా?",
            "Save this category fee configuration?": "ఈ వర్గ రుసుము అమరికను భద్రపరచాలా?",
            "Save the complaint status and resolution notes?": "ఫిర్యాదు స్థితి మరియు పరిష్కార గమనికలను భద్రపరచాలా?"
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
            "MARKETPLACE ACTIVITY": "मार्केटप्लेस गतिविधियाँ",
            "Service and trust signals": "सेवा और भरोसे के संकेत",
            "Live workload, verification queues, and marketplace activity.": "वर्तमान कार्यभार, सत्यापन कतारें और मार्केटप्लेस गतिविधियाँ।",
            "Total bookings": "कुल बुकिंग",
            "All booking requests": "सभी बुकिंग अनुरोध",
            "Completed bookings": "पूरी हुई बुकिंग",
            "Bookings marked complete": "पूर्ण के रूप में चिह्नित बुकिंग",
            "Booking requests": "बुकिंग अनुरोध",
            "Awaiting worker response": "वर्कर के जवाब की प्रतीक्षा",
            "Inspections": "निरीक्षण",
            "Quotations": "कोटेशन",
            "Active jobs": "सक्रिय काम",
            "Work in progress or awaiting completion": "काम जारी है या पूरा होने की प्रतीक्षा में है",
            "Completed jobs": "पूरे हुए काम",
            "Jobs marked completed": "पूर्ण के रूप में चिह्नित काम",
            "Open opportunities": "खुले अवसर",
            "Customer-posted jobs awaiting a worker": "वर्कर की प्रतीक्षा में ग्राहक द्वारा पोस्ट किए गए काम",
            "Open complaints": "खुली शिकायतें",
            "Complaints awaiting review": "समीक्षा की प्रतीक्षा में शिकायतें",
            "Pending identity checks": "लंबित पहचान जाँच",
            "Worker identity reviews": "वर्कर पहचान समीक्षा",
            "Pending skill checks": "लंबित कौशल जाँच",
            "Worker qualification reviews": "वर्कर योग्यता समीक्षा",
            "Travel-origin requests": "यात्रा प्रारंभ स्थान अनुरोध",
            "Awaiting admin decision": "एडमिन के निर्णय की प्रतीक्षा",
            "Support requests": "सहायता अनुरोध",
            "Reviews": "समीक्षाएँ",
            "Customer reviews submitted": "ग्राहकों द्वारा जमा की गई समीक्षाएँ",
            "DATA & INSIGHTS": "डेटा और जानकारी",
            "Understand your platform": "अपने प्लेटफ़ॉर्म को समझें",
            "A visual breakdown of the KaamConnect community and account health.": "कामकनेक्ट समुदाय और खाता स्थिति का दृश्य विवरण।",
            "Live account data": "लाइव खाता डेटा",
            "COMMUNITY COMPOSITION": "समुदाय की संरचना",
            "Who uses KaamConnect?": "KaamConnect का उपयोग कौन करता है?",
            "Admins": "एडमिन",
            "ACCOUNT DISTRIBUTION": "खाता वितरण",
            "Account health": "खाता स्थिति",
            "Accounts classified": "वर्गीकृत खाते",
            "ADMIN QUEUE": "एडमिन कतार",
            "Items requiring attention": "ध्यान देने योग्य आइटम",
            "Prioritized review queues based on current platform records.": "मौजूदा प्लेटफ़ॉर्म रिकॉर्ड के आधार पर प्राथमिकता वाली समीक्षा कतारें।",
            "Identity reviews": "पहचान समीक्षाएँ",
            "Skill reviews": "कौशल समीक्षाएँ",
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
            "Back to Control Center": "नियंत्रण केंद्र पर वापस जाएँ",
            "Customer accounts": "ग्राहक खाते",
            "Worker accounts": "वर्कर खाते",
            "Search customers": "ग्राहक खोजें",
            "Search workers": "वर्कर खोजें",
            "Account status": "खाते की स्थिति",
            "All statuses": "सभी स्थितियाँ",
            "Any status": "कोई भी स्थिति",
            "Identity": "पहचान",
            "Skills": "कौशल",
            "Search": "खोजें",
            "Previous": "पिछला",
            "Next": "अगला",
            "Details": "विवरण",
            "No customers found": "कोई ग्राहक नहीं मिला",
            "No workers found": "कोई वर्कर नहीं मिला",
            "Customer details": "ग्राहक विवरण",
            "Worker details": "वर्कर विवरण",
            "Account actions": "खाता कार्रवाई",
            "Account history": "खाता इतिहास",
            "Verification history": "सत्यापन इतिहास",
            "Qualifications": "योग्यताएँ",
            "Request reverification": "पुनः सत्यापन का अनुरोध",
            "Identity review queue": "पहचान समीक्षा कतार",
            "Skill certificate review queue": "कौशल प्रमाणपत्र समीक्षा कतार",
            "Secure preview": "सुरक्षित पूर्वावलोकन",
            "Download": "डाउनलोड",
            "Review reason": "समीक्षा का कारण",
            "Approve": "स्वीकृत करें",
            "Reject": "अस्वीकार करें",
            "No pending documents": "कोई लंबित दस्तावेज़ नहीं",
            "Service categories": "सेवा श्रेणियाँ",
            "New category": "नई श्रेणी",
            "Category name": "श्रेणी का नाम",
            "Description": "विवरण",
            "Create category": "श्रेणी बनाएँ",
            "Specialisations": "विशेषताएँ",
            "Add specialisation": "विशेषता जोड़ें",
            "Inspection fee configuration": "निरीक्षण शुल्क कॉन्फ़िगरेशन",
            "Default inspection fees": "डिफ़ॉल्ट निरीक्षण शुल्क",
            "Base inspection fee": "आधार निरीक्षण शुल्क",
            "Travel charge per kilometre": "प्रति किलोमीटर यात्रा शुल्क",
            "Minimum inspection fee": "न्यूनतम निरीक्षण शुल्क",
            "Maximum inspection fee": "अधिकतम निरीक्षण शुल्क",
            "Save global configuration": "वैश्विक कॉन्फ़िगरेशन सहेजें",
            "Fees by service category": "सेवा श्रेणी के अनुसार शुल्क",
            "Complaint management": "शिकायत प्रबंधन",
            "Filter status": "स्थिति फ़िल्टर",
            "Apply filter": "फ़िल्टर लागू करें",
            "No complaints found": "कोई शिकायत नहीं मिली",
            "Complaint details": "शिकायत विवरण",
            "New status": "नई स्थिति",
            "Resolution notes": "समाधान नोट्स",
            "Save complaint update": "शिकायत अपडेट सहेजें",
            "Administrator profile": "एडमिन प्रोफ़ाइल",
            "Full name": "पूरा नाम",
            "Phone number": "फ़ोन नंबर",
            "Save profile": "प्रोफ़ाइल सहेजें",
            "Active": "सक्रिय",
            "Inactive": "निष्क्रिय",
            "Blocked": "अवरुद्ध",
            "Pending": "लंबित",
            "Verified": "सत्यापित",
            "Rejected": "अस्वीकृत",
            "Not submitted": "जमा नहीं किया गया",
            "Open": "खुला",
            "Under review": "समीक्षाधीन",
            "Resolved": "हल किया गया",
            "Page": "पृष्ठ",
            "of": "में से",
            "Name, email or phone": "नाम, ईमेल या फ़ोन",
            "Reason for approval": "स्वीकृति का कारण",
            "Reason for rejection": "अस्वीकृति का कारण",
            "Apply this account status action?": "क्या यह खाता स्थिति कार्रवाई लागू करें?",
            "Approve this verification document?": "क्या इस सत्यापन दस्तावेज़ को स्वीकृत करें?",
            "Reject this verification document?": "क्या इस सत्यापन दस्तावेज़ को अस्वीकार करें?",
            "Request identity reverification?": "क्या पहचान का पुनः सत्यापन अनुरोध करें?",
            "Request skill reverification?": "क्या कौशल का पुनः सत्यापन अनुरोध करें?",
            "Save the global inspection fee configuration?": "क्या वैश्विक निरीक्षण शुल्क कॉन्फ़िगरेशन सहेजें?",
            "Save this category fee configuration?": "क्या इस श्रेणी शुल्क कॉन्फ़िगरेशन को सहेजें?",
            "Save the complaint status and resolution notes?": "क्या शिकायत स्थिति और समाधान नोट्स सहेजें?"
        }
    };

    function normalize(value) {
        return value.replace(/\s+/g, " ").trim();
    }

    const originalNodes = [];
    const originalPlaceholders = Array.from(
        document.querySelectorAll("[placeholder]"),
        element => ({
            element,
            english: element.getAttribute("placeholder")
        })
    );
    const originalConfirmations = Array.from(
        document.querySelectorAll("[data-confirm]"),
        element => ({
            element,
            english: element.getAttribute("data-confirm")
        })
    );

    const walker = document.createTreeWalker(
        document.body,
        NodeFilter.SHOW_TEXT,
        {
            acceptNode(node) {
                const parent = node.parentElement;

                if (!parent ||
                    parent.closest("script,style,noscript")) {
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

        originalPlaceholders.forEach(item => {
            const translated = dictionary[normalize(item.english)];
            item.element.setAttribute(
                "placeholder",
                translated === undefined ? item.english : translated
            );
        });

        originalConfirmations.forEach(item => {
            const translated = dictionary[normalize(item.english)];
            item.element.setAttribute(
                "data-confirm",
                translated === undefined ? item.english : translated
            );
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
