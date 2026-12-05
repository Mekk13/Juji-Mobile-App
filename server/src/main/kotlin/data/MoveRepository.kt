package com.example.data

import com.example.model.Move
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import org.slf4j.LoggerFactory

object MoveRepository {
    private val log = LoggerFactory.getLogger("MoveRepository")

    private fun ResultRow.toMove() = Move(
        id = this[MovesTable.id].value,
        name = this[MovesTable.name],
        category = this[MovesTable.category],
        startingPosition = this[MovesTable.startingPosition],
        attempted = this[MovesTable.attempted],
        lastAttempt = this[MovesTable.lastAttempt],
        timesPracticed = this[MovesTable.timesPracticed],
        proficiency = this[MovesTable.proficiency]
    )

    fun getAll() : List<Move>?{
        try{
            val m = transaction {MovesTable.selectAll().map { it.toMove() } }
            log.info("All moves fetched")
            return m
        }catch(e:Exception){
            log.error("Error getting all moves", e)
            return null
        }
    }


    fun add(move: Move): Move? {
        try{
            val newId = transaction {
                MovesTable.insertAndGetId {
                    it[name] = move.name
                    it[category] = move.category
                    it[startingPosition] = move.startingPosition
                    it[attempted] = move.attempted
                    it[lastAttempt] = move.lastAttempt
                    it[timesPracticed] = move.timesPracticed
                    it[proficiency] = move.proficiency
                }
            }
            val newMove = move.copy(id = newId.value)
            log.info("New move added : $newMove")
            return newMove
        }catch (e: Exception){
            log.warn("Error: Move not added", e)
            return null
        }
    }

    fun delete(id: Int): Boolean {
        try{
            val count = transaction{
                MovesTable.deleteWhere{
                    MovesTable.id eq id
                }
            }
            val removed = count > 0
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
            val updatedRows = transaction{
                MovesTable.update({ MovesTable.id eq id }) {
                    it[name] = newMove.name
                    it[category] = newMove.category
                    it[startingPosition] = newMove.startingPosition
                    it[attempted] = newMove.attempted
                    it[lastAttempt] = newMove.lastAttempt
                    it[timesPracticed] = newMove.timesPracticed
                    it[proficiency] = newMove.proficiency
                }
            }
            if (updatedRows == 0) {
                log.warn("Move $id not found in database")
                return false
            }
            log.info("Updated move $id")
            return true
        }catch (e: Exception){
            log.warn("Update error: could not update", e)
            return false
        }
    }
}