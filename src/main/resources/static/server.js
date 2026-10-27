const express = require('express');
const http = require('http');
const WebSocket = require('ws');

const app = express();
const server = http.createServer(app);
const wss = new WebSocket.Server({ server });

// Store connected clients
const clients = {
    admin: null,
    users: new Map(),
    riders: new Map()
};

// Store data
const orders = [];
const pendingRequests = [];

wss.on('connection', (ws, req) => {
    console.log('🔌 New connection');

    ws.on('message', (message) => {
        try {
            const data = JSON.parse(message);
            console.log('📥 Received:', data.type);

            // Route messages based on type
            switch(data.type) {
                case 'admin_online':
                    clients.admin = ws;
                    broadcastToAll('admin_online', data);
                    break;

                case 'user_online':
                    clients.users.set(data.userId, ws);
                    broadcastToAll('user_online', data);
                    break;

                case 'rider_online':
                    clients.riders.set(data.riderId, ws);
                    broadcastToAll('rider_online', data);
                    break;

                case 'new_order':
                    handleNewOrder(data);
                    break;

                case 'order_request':
                    handleOrderRequest(data);
                    break;

                case 'order_assign':
                    handleOrderAssign(data);
                    break;

                case 'status_update':
                    handleStatusUpdate(data);
                    break;

                case 'chat_message':
                    handleChatMessage(data);
                    break;
            }
        } catch (error) {
            console.error('❌ Error parsing message:', error);
        }
    });

    ws.on('close', () => {
        console.log('🔌 Connection closed');
    });
});

function handleNewOrder(order) {
    orders.push(order);

    // Notify admin
    if (clients.admin) {
        clients.admin.send(JSON.stringify({
            type: 'new_order',
            data: order
        }));
    }

    // Broadcast to riders
    clients.riders.forEach((riderWs, riderId) => {
        riderWs.send(JSON.stringify({
            type: 'available_order',
            data: order
        }));
    });

    console.log(`📦 New order: ${order.orderId}`);
}

function handleOrderRequest(request) {
    pendingRequests.push(request);

    // Notify admin
    if (clients.admin) {
        clients.admin.send(JSON.stringify({
            type: 'order_request',
            data: request
        }));
    }

    console.log(`🤚 Order request: ${request.orderId} by ${request.riderName}`);
}

function handleOrderAssign(assignment) {
    // Notify rider
    const riderWs = clients.riders.get(assignment.riderId);
    if (riderWs) {
        riderWs.send(JSON.stringify({
            type: 'order_assigned',
            data: assignment
        }));
    }

    // Notify user
    const userWs = clients.users.get(assignment.userId);
    if (userWs) {
        userWs.send(JSON.stringify({
            type: 'rider_assigned',
            data: assignment
        }));
    }

    console.log(`📝 Order assigned: ${assignment.orderId} to ${assignment.riderName}`);
}

function handleStatusUpdate(update) {
    // Update order status
    const order = orders.find(o => o.orderId === update.orderId);
    if (order) {
        order.status = update.status;

        // Notify user
        const userWs = clients.users.get(order.userId);
        if (userWs) {
            userWs.send(JSON.stringify({
                type: 'order_status_update',
                data: update
            }));
        }

        // Notify admin
        if (clients.admin) {
            clients.admin.send(JSON.stringify({
                type: 'order_status_update',
                data: update
            }));
        }

        console.log(`🔄 Status update: ${update.orderId} -> ${update.status}`);
    }
}

function handleChatMessage(chat) {
    // Route chat message to recipient
    if (chat.to === 'admin' && clients.admin) {
        clients.admin.send(JSON.stringify({
            type: 'chat_message',
            data: chat
        }));
    } else if (chat.to === 'rider') {
        const riderWs = clients.riders.get(chat.riderId);
        if (riderWs) {
            riderWs.send(JSON.stringify({
                type: 'chat_message',
                data: chat
            }));
        }
    } else {
        const userWs = clients.users.get(chat.userId);
        if (userWs) {
            userWs.send(JSON.stringify({
                type: 'chat_message',
                data: chat
            }));
        }
    }
}

function broadcastToAll(type, data) {
    const message = JSON.stringify({ type, data });

    // Broadcast to all connected clients
    wss.clients.forEach(client => {
        if (client.readyState === WebSocket.OPEN) {
            client.send(message);
        }
    });
}

// Serve static files
app.use(express.static('.'));
app.get('/', (req, res) => {
    res.send('FoodPanda Server is running');
});

const PORT = process.env.PORT || 8085;
server.listen(PORT, () => {
    console.log(`🚀 Server running on port ${PORT}`);
    console.log(`🌐 WebSocket server ready at ws://localhost:${PORT}`);
});