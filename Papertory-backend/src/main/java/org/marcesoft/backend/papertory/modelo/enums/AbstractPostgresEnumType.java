package org.marcesoft.backend.papertory.modelo.enums;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Objects;

/**
 * Tipo de usuario Hibernate para mapear tipos {@code ENUM} nativos de PostgreSQL
 * cuyos literales en base de datos se corresponden con {@link EnumConCodigo#getCodigo()}.
 */
public abstract class AbstractPostgresEnumType<E extends Enum<E> & EnumConCodigo> implements UserType<E> {

    private final Class<E> tipoEnum;

    protected AbstractPostgresEnumType(Class<E> tipoEnum) {
        this.tipoEnum = tipoEnum;
    }

    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    @Override
    public Class<E> returnedClass() {
        return tipoEnum;
    }

    @Override
    public boolean equals(E x, E y) {
        return Objects.equals(x, y);
    }

    @Override
    public int hashCode(E x) {
        return Objects.hashCode(x);
    }

    @Override
    public E nullSafeGet(ResultSet rs, int position, SharedSessionContractImplementor session, Object owner)
            throws SQLException {
        String valor = rs.getString(position);
        if (rs.wasNull() || valor == null) {
            return null;
        }
        return EnumConCodigo.desdeCodigo(tipoEnum, valor);
    }

    @Override
    public void nullSafeSet(PreparedStatement st, E value, int index, SharedSessionContractImplementor session)
            throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
        } else {
            st.setObject(index, value.getCodigo(), Types.OTHER);
        }
    }

    @Override
    public E deepCopy(E value) {
        return value;
    }

    @Override
    public boolean isMutable() {
        return false;
    }

    @Override
    public Serializable disassemble(E value) {
        return value;
    }

    @Override
    public E assemble(Serializable cached, Object owner) {
        return tipoEnum.cast(cached);
    }
}
