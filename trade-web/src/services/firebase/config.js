import firebase from "firebase";

var firebaseConfig = {
    apiKey: "AIzaSyCxysemHTfmLTPDysGo9KSBoMNtxYNzHYI",
    authDomain: "tcmarket-dev.firebaseapp.com",
    projectId: "tcmarket-dev",
    storageBucket: "tcmarket-dev.appspot.com",
    messagingSenderId: "222563428570",
    appId: "1:222563428570:web:593689a70b5094d0dc9de3",
    measurementId: "G-Y19RTEBR7V",
    databaseURL: "https://tcmarket-dev-default-rtdb.asia-southeast1.firebasedatabase.app",
};

export const init = !firebase.apps.length ? firebase.initializeApp(firebaseConfig) : firebase.app;

export const SF = firebase.storage();

export default firebase;
