import firebase from "firebase";

var firebaseConfig = {
    apiKey: "AIzaSyBibbF8TnPpZelt2p067NqzZL95smxgOIM",
    authDomain: "chat-realtime-shop-hair.firebaseapp.com",
    projectId: "chat-realtime-shop-hair",
    storageBucket: "chat-realtime-shop-hair.appspot.com",
    messagingSenderId: "781193889283",
    appId: "1:781193889283:web:79ab0c23362a2327903036",
    measurementId: "G-23N78C67LC",
    databaseURL: "https://chat-realtime-shop-hair-default-rtdb.firebaseio.com/",
};

export const init = !firebase.apps.length ? firebase.initializeApp(firebaseConfig) : firebase.app;

export const SF = firebase.storage();

export default firebase;
