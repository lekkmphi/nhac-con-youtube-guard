package com.ytguard.tv

// QR Model 2, version 2-L in byte mode, one block, fixed mask 0.
// Only encodes the local HTTPS address. Pairing secrets never enter the URL.
internal object ConnectQr {
    fun matrix(url: String): Array<BooleanArray> {
        val bytes = url.toByteArray(Charsets.US_ASCII)
        require(bytes.size <= 32)
        val words = IntArray(44)
        var bits = 0
        fun write(n: Int, length: Int) {
            for (i in length - 1 downTo 0) {
                val k = bits++
                words[k / 8] = words[k / 8] or (((n ushr i) and 1) shl (7 - k % 8))
            }
        }
        write(4, 4)
        write(bytes.size, 8)
        bytes.forEach { write(it.toInt(), 8) }
        write(0, 4)
        val firstPad = bits / 8
        for (i in firstPad until 34) words[i] = if ((i - firstPad) % 2 == 0) 236 else 17
        // Ten Reed–Solomon parity bytes over GF(256), generator for QR level L.
        val generator = intArrayOf(216,194,159,111,199,94,95,113,157,193)
        fun multiply(a: Int, b: Int): Int {
            var z = 0
            for (bit in 7 downTo 0) {
                z = (z shl 1) xor ((z ushr 7) * 0x11d)
                if (b and (1 shl bit) != 0) z = z xor a
            }
            return z
        }
        for (i in 0 until 34) {
            val lead = words[i] xor words[34]
            for (j in 0..9) words[34 + j] = (if (j < 9) words[35 + j] else 0) xor multiply(lead, generator[j])
        }
        val grid = Array(25) { BooleanArray(25) }
        val fixed = Array(25) { BooleanArray(25) }
        fun set(x: Int, y: Int, black: Boolean) {
            if (x !in 0..24 || y !in 0..24) return
            fixed[y][x] = true
            grid[y][x] = black
        }
        for (i in 0..24) { set(6, i, i % 2 == 0); set(i, 6, i % 2 == 0) }
        fun target(x: Int, y: Int, radius: Int) {
            for (a in -radius..radius) for (b in -radius..radius) {
                val d = maxOf(kotlin.math.abs(a), kotlin.math.abs(b))
                set(x + a, y + b, if (radius == 4) d != 4 && d != 2 else d != 1)
            }
        }
        target(3,3,4); target(21,3,4); target(3,21,4); target(18,18,2)
        fun fmt(i: Int) = 0x77c4 and (1 shl i) != 0
        for (i in 0..5) set(8,i,fmt(i))
        set(8,7,fmt(6)); set(8,8,fmt(7)); set(7,8,fmt(8))
        for (i in 9..14) set(14-i,8,fmt(i))
        for (i in 0..7) set(24-i,8,fmt(i))
        for (i in 8..14) set(8,10+i,fmt(i))
        set(8,17,true)
        var k = 0
        var col = 24
        var up = true
        while (col > 0) {
            if (col == 6) col--
            for (row in 0..24) {
                val y = if (up) 24-row else row
                for (x in col downTo col-1) if (!fixed[y][x]) {
                    val bit = k < 352 && (words[k/8] ushr (7-k%8)) and 1 != 0
                    grid[y][x] = bit xor ((x + y) % 2 == 0)
                    k++
                }
            }
            up = !up
            col -= 2
        }
        return grid
    }
}
