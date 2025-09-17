var stompClient = null;
var notificationCount = 0;

$(document).ready(function () {
    console.log("Index page is ready");
    connect();

    $("#send").click(function () {
        sendMessage();
    });

    $("#send-private").click(function () {
        var privateMessage = $("#private-message").val();
        var jsonData;
        try {
            jsonData = JSON.parse(privateMessage);
        } catch (error) {
            console.error("Error parsing JSON:", error);
        }

        sendPrivateMessage(jsonData);
    });

    $("#notifications").click(function () {
        resetNotificationCount();
    });
});

function connect() {
    var socket = new SockJS('/our-websocket');
    stompClient = Stomp.over(socket);
    stompClient.connect({"transId":"531a07e2-8c4f-4299-ba0b-ef1471878cd6"}, function (frame) {
        console.log('Connected: ' + frame);
        updateNotificationDisplay();

        stompClient.subscribe('/topic/messages', function (message) {
            showMessage(JSON.parse(message.body).content);
        });

        stompClient.subscribe('/user/topic/private-messages', function (message) {
            showMessage(JSON.parse(message.body).content);
        });

        stompClient.subscribe('/topic/global-notifications', function (message) {
            notificationCount = notificationCount + 1;
            updateNotificationDisplay();
        });

        stompClient.subscribe('/user/topic/private-notifications', function (message) {
            notificationCount = notificationCount + 1;
            updateNotificationDisplay();

        });
    });
}

function showMessage(message) {
    $("#messages").append("<tr><td>" + message + "</td></tr>");
}

function sendMessage() {

    console.log("sending message");
    stompClient.send("/ws/message", {}, JSON.stringify({
        'messageContent': $("#message").val(),
        'transactionId': $("#tran-id").val()
    }));
}

function sendPrivateMessage(privateMessage) {
    console.log("sending private message");
    stompClient.send("/ws/private-message", {}, JSON.stringify(privateMessage));
}

function updateNotificationDisplay() {
    if (notificationCount == 0) {
        $('#notifications').hide();
    } else {
        $('#notifications').show();
        $('#notifications').text(notificationCount);
    }
}

function resetNotificationCount() {
    notificationCount = 0;
    updateNotificationDisplay();
}
