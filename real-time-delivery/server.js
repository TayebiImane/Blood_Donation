const express = require("express")
const http = require("http")
const { Server } = require("socket.io")

const app = express()
const server = http.createServer(app)

const io = new Server(server, {
    cors: {
        origin: "*",
        methods: ["GET", "POST"]
    }
})

io.on("connection", (socket) => {
    socket.on("chat_updated", () => {
        socket.broadcast.emit("chat_updated")
    })
})


server.listen(4000, () => {
    console.log("Server started on port 4000")
})