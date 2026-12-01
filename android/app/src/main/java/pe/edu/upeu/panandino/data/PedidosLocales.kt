package pe.edu.upeu.panandino.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import pe.edu.upeu.panandino.domain.Pedido

class PedidosLocales(context: Context) : SQLiteOpenHelper(context, "panandino.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE pedidos (local_id INTEGER PRIMARY KEY AUTOINCREMENT, server_id INTEGER, producto TEXT NOT NULL, cantidad INTEGER NOT NULL, fecha TEXT NOT NULL, turno TEXT NOT NULL, cliente TEXT NOT NULL, estado TEXT NOT NULL, operacion TEXT, oculto INTEGER NOT NULL DEFAULT 0)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    @Synchronized fun listar(fecha: String): List<Pedido> {
        val filas = readableDatabase.rawQuery("SELECT local_id, server_id, producto, cantidad, fecha, turno, cliente, estado FROM pedidos WHERE fecha=? AND oculto=0 ORDER BY local_id", arrayOf(fecha))
        return filas.use { c -> buildList { while (c.moveToNext()) add(Pedido(c.getLong(1).takeIf { !c.isNull(1) } ?: -c.getLong(0), c.getString(2), c.getInt(3), c.getString(4), c.getString(5), c.getString(6), c.getString(7))) } }
    }

    @Synchronized fun reemplazarServidor(fecha: String, pedidos: List<Pedido>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("pedidos", "fecha=? AND operacion IS NULL", arrayOf(fecha))
            pedidos.forEach { p ->
                val v = android.content.ContentValues().apply {
                    put("server_id", p.id); put("producto", p.producto); put("cantidad", p.cantidad); put("fecha", p.fechaEntrega)
                    put("turno", p.turno); put("cliente", p.cliente); put("estado", p.estado); putNull("operacion"); put("oculto", 0)
                }
                db.insertWithOnConflict("pedidos", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    @Synchronized fun guardar(p: Pedido, operacion: String) {
        val db = writableDatabase
        val v = android.content.ContentValues().apply {
            p.id?.takeIf { it > 0 }?.let { put("server_id", it) }
            put("producto", p.producto); put("cantidad", p.cantidad); put("fecha", p.fechaEntrega); put("turno", p.turno)
            put("cliente", p.cliente); put("estado", p.estado); put("operacion", operacion); put("oculto", 0)
        }
        val serverId = p.id?.takeIf { it > 0 }
        if (serverId == null) db.insert("pedidos", null, v) else db.update("pedidos", v, "server_id=?", arrayOf(serverId.toString()))
    }

    @Synchronized fun marcarBorrado(id: Long) {
        val db = writableDatabase
        if (id < 0) db.delete("pedidos", "local_id=?", arrayOf((-id).toString()))
        else db.execSQL("UPDATE pedidos SET operacion='DELETE', oculto=1 WHERE server_id=?", arrayOf(id))
    }

    @Synchronized fun pendientes(): List<Triple<Long, String, Pedido>> {
        val c = readableDatabase.rawQuery("SELECT local_id, server_id, producto, cantidad, fecha, turno, cliente, estado, operacion FROM pedidos WHERE operacion IS NOT NULL", null)
        return c.use { filas -> buildList { while (filas.moveToNext()) {
            val localId = filas.getLong(0); val serverId = filas.getLong(1).takeIf { !filas.isNull(1) }
            val pedido = Pedido(serverId ?: -localId, filas.getString(2), filas.getInt(3), filas.getString(4), filas.getString(5), filas.getString(6), filas.getString(7))
            add(Triple(localId, filas.getString(8), pedido))
        } } }
    }

    @Synchronized fun confirmar(localId: Long, nuevoId: Long? = null) {
        if (nuevoId == null) writableDatabase.delete("pedidos", "local_id=?", arrayOf(localId.toString()))
        else writableDatabase.execSQL("UPDATE pedidos SET server_id=?, operacion=NULL, oculto=0 WHERE local_id=?", arrayOf(nuevoId, localId))
    }
}
