/*
 * automation: org.nrg.automation.services.impl.hibernate.HibernateScriptService
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.automation.services.impl.hibernate;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.nrg.automation.entities.Script;
import org.nrg.automation.repositories.ScriptRepository;
import org.nrg.automation.services.ScriptService;
import org.nrg.framework.generics.GenericUtils;
import org.nrg.framework.orm.hibernate.AbstractHibernateEntityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.DataFormatException;

/**
 * HibernateScriptService class.
 */
@Service
@Slf4j
public class HibernateScriptService extends AbstractHibernateEntityService<Script, ScriptRepository> implements ScriptService {
    @Autowired
    public HibernateScriptService(final SessionFactory sessionFactory) {
        _sessionFactory = sessionFactory;
    }

    /**
     * A convenience test for the existence of a script with the indicated script ID.
     *
     * @param scriptId The ID of the script to test for.
     *
     * @return <b>true</b> if a script with the indicated ID exists, <b>false</b> otherwise.
     */
    @Override
    @Transactional
    public boolean hasScript(final String scriptId) {
        final Session session = _sessionFactory.getCurrentSession();
        final Query   query   = session.createQuery("select count(*) from Script where scriptId = :scriptId and enabled = true").setString("scriptId", scriptId);
        return ((Long) query.uniqueResult()) > 0;
    }

    /**
     * Retrieves the {@link org.nrg.automation.entities.Script} with the indicated script ID.
     *
     * @param scriptId The {@link org.nrg.automation.entities.Script#getScriptId() script ID} of the script to
     *                 retrieve.
     *
     * @return The script with the indicated scriptId, if it exists, <b>null</b> otherwise.
     */
    @Override
    @Transactional
    public Script getByScriptId(final String scriptId) {
        final List<Script> scripts = getDao().findByProperty("scriptId", scriptId);
        return scripts != null && !scripts.isEmpty() ? scripts.get(0) : null;
    }

    @Override
    @Transactional
    public Object getVersion(final String scriptId, final String version) {
        final Session     session = _sessionFactory.getCurrentSession();
        final Long        id      = (Long) session.createQuery("select id from Script where script_id='" + scriptId + "'").list().get(0);
        final AuditReader reader  = AuditReaderFactory.get(session);
        return ((Object[]) reader.createQuery().forRevisionsOfEntity(Script.class, false, true).add(AuditEntity.id().eq(id)).add(AuditEntity.revisionNumber().eq(Integer.parseInt(version))).getResultList().get(0))[0];
    }

    @Override
    @Transactional
    public List<String> getVersions(final String scriptId) {
        final Session    session = _sessionFactory.getCurrentSession();
        final Long       id      = (Long) session.createQuery("select id from Script where script_id='" + scriptId + "'").list().get(0);
        final AuditQuery query   = AuditReaderFactory.get(session).createQuery().forRevisionsOfEntity(Script.class, false, true).add(AuditEntity.id().eq(id));
        return GenericUtils.convertToTypedList(query.getResultList(), Object[].class).stream().map(revision -> revision[1]).map(DefaultRevisionEntity.class::cast).map(DefaultRevisionEntity::getId).map(Object::toString).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void writeScriptToFile(final String scriptId, final String filePath) {
        final Script script = getByScriptId(scriptId);
        try {
            FileUtils.writeStringToFile(new File(filePath), script.getContent(), Charset.defaultCharset());
        } catch (IOException e) {
            log.error("An error occurred trying to write the script for ID " + scriptId + " out to the file path " + filePath, e);
        }
    }

    @Override
    public List<Script> findAll() {
        return getAll();
    }

    @Override
    public Optional<Script> findByScriptIdAndVersion(final String scriptId, final String version) throws DataFormatException {
        if (StringUtils.isBlank(scriptId)) {
            throw new DataFormatException("The requested script ID" + scriptId + " wasn't found ");
        }
        if (StringUtils.isNotBlank(version)) {
            return Optional.ofNullable((Script) getVersion(scriptId, version));
        }
        // They're requesting a specific script, so return that to them.
        final Script script = getByScriptId(scriptId);
        if (script == null && scriptId.equalsIgnoreCase(SPLIT_PETMR_SESSION_ID)) {
            return Optional.of(DEFAULT_SPLIT_PETMR_SESSION_SCRIPT);
        }
        return Optional.ofNullable(script);
    }

    @Override
    public void updateScript(final String scriptId, final Script script) {

    }

    @Override
    public void deleteScript(final String scriptId) {

    }

    private final SessionFactory _sessionFactory;
}
