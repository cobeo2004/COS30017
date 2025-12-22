package com.example.mobile_latest.`data`.local.dao

import androidx.lifecycle.LiveData
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.mobile_latest.`data`.local.entity.Budget
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BudgetDao_Impl(
  __db: RoomDatabase,
) : BudgetDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfBudget: EntityInsertAdapter<Budget>

  private val __deleteAdapterOfBudget: EntityDeleteOrUpdateAdapter<Budget>

  private val __updateAdapterOfBudget: EntityDeleteOrUpdateAdapter<Budget>
  init {
    this.__db = __db
    this.__insertAdapterOfBudget = object : EntityInsertAdapter<Budget>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `budgets` (`id`,`monthYear`,`totalBudget`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Budget) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.monthYear)
        statement.bindDouble(3, entity.totalBudget)
        statement.bindLong(4, entity.createdAt)
        statement.bindLong(5, entity.updatedAt)
      }
    }
    this.__deleteAdapterOfBudget = object : EntityDeleteOrUpdateAdapter<Budget>() {
      protected override fun createQuery(): String = "DELETE FROM `budgets` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Budget) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfBudget = object : EntityDeleteOrUpdateAdapter<Budget>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `budgets` SET `id` = ?,`monthYear` = ?,`totalBudget` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Budget) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.monthYear)
        statement.bindDouble(3, entity.totalBudget)
        statement.bindLong(4, entity.createdAt)
        statement.bindLong(5, entity.updatedAt)
        statement.bindLong(6, entity.id)
      }
    }
  }

  public override suspend fun insert(budget: Budget): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfBudget.insertAndReturnId(_connection, budget)
    _result
  }

  public override suspend fun delete(budget: Budget): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfBudget.handle(_connection, budget)
  }

  public override suspend fun update(budget: Budget): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfBudget.handle(_connection, budget)
  }

  public override fun getAllBudgets(): LiveData<List<Budget?>> {
    val _sql: String = "SELECT * FROM budgets ORDER BY monthYear DESC"
    return __db.invalidationTracker.createLiveData(arrayOf("budgets"), false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMonthYear: Int = getColumnIndexOrThrow(_stmt, "monthYear")
        val _columnIndexOfTotalBudget: Int = getColumnIndexOrThrow(_stmt, "totalBudget")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<Budget?> = mutableListOf()
        while (_stmt.step()) {
          val _item: Budget?
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMonthYear: String
          _tmpMonthYear = _stmt.getText(_columnIndexOfMonthYear)
          val _tmpTotalBudget: Double
          _tmpTotalBudget = _stmt.getDouble(_columnIndexOfTotalBudget)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = Budget(_tmpId,_tmpMonthYear,_tmpTotalBudget,_tmpCreatedAt,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getBudgetByMonth(monthYear: String): LiveData<Budget?> {
    val _sql: String = "SELECT * FROM budgets WHERE monthYear = ?"
    return __db.invalidationTracker.createLiveData(arrayOf("budgets"), false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthYear)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMonthYear: Int = getColumnIndexOrThrow(_stmt, "monthYear")
        val _columnIndexOfTotalBudget: Int = getColumnIndexOrThrow(_stmt, "totalBudget")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: Budget?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMonthYear: String
          _tmpMonthYear = _stmt.getText(_columnIndexOfMonthYear)
          val _tmpTotalBudget: Double
          _tmpTotalBudget = _stmt.getDouble(_columnIndexOfTotalBudget)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = Budget(_tmpId,_tmpMonthYear,_tmpTotalBudget,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getBudgetByMonthSync(monthYear: String): Budget? {
    val _sql: String = "SELECT * FROM budgets WHERE monthYear = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, monthYear)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfMonthYear: Int = getColumnIndexOrThrow(_stmt, "monthYear")
        val _columnIndexOfTotalBudget: Int = getColumnIndexOrThrow(_stmt, "totalBudget")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: Budget?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpMonthYear: String
          _tmpMonthYear = _stmt.getText(_columnIndexOfMonthYear)
          val _tmpTotalBudget: Double
          _tmpTotalBudget = _stmt.getDouble(_columnIndexOfTotalBudget)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = Budget(_tmpId,_tmpMonthYear,_tmpTotalBudget,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
