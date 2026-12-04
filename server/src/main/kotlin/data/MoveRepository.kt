package com.example.data

import com.example.model.Move
import org.slf4j.LoggerFactory

object MoveRepository {
    private val moves = mutableListOf<Move>()
    private var nextId = 1
    private val log = LoggerFactory.getLogger("MoveRepository")

    fun getAll() : List<Move>?{
        try{
            val m: List<Move> = moves.toList()
            log.info("All moves fetched")
            return m

        }catch(e:Exception){
            log.error("Error getting all moves", e)
            return null
        }
    }


    fun add(move: Move): Move? {
        try{
            val newMove = move.copy(id = nextId++)
            moves.add(newMove)
            log.info("New move added : $newMove")
            return newMove
        }catch (e: Exception){
            log.warn("Error: Move not added", e)
            return null
        }
    }

    fun delete(id: Int): Boolean {
        try{
            val removed = moves.removeIf { it.id == id }
            if (removed) log.info("Deleted move $id") else log.warn("Move $id not found")
            return removed
        }
        catch (e: Exception){
            log.warn("Delete error idk man", e)
            return false
        }
    }

    fun update(id: Int, newMove: Move): Boolean {
        try {
            val index = moves.indexOfFirst { it.id == id }
            if (index == -1) {
                log.warn("Move $id not found in database")
                return false
            }
            moves[index] = newMove.copy(id = id)
            log.info("Updated move $id")
            return true
        }catch (e: Exception){
            log.warn("Update error: could not update", e)
            return false
        }
    }
}