/*
 * automation: org.nrg.automation.services.ScriptService
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.automation.services;

import org.nrg.automation.entities.Script;
import org.nrg.framework.orm.hibernate.BaseHibernateService;

import java.util.List;
import java.util.Optional;
import java.util.zip.DataFormatException;

/**
 * ScriptService interface.
 */
public interface ScriptService extends BaseHibernateService<Script> {
    String SPLIT_PETMR_SESSION_ID             = "SplitPetMrSessions";
    String DEFAULT_SPLIT_PETMR_SESSION_FILTER = "{\n" +
                                                "    \"mode\": \"modalityMap\",\n" +
                                                "    \"exclude\": \"/^yes$/i.test('#BurnedInAnnotation#')\",\n" +
                                                "    \"PT\": \"'#Modality#' == 'PT' || ('#Modality#' == 'MR' && /^.*MRAC.*$/.test('#SeriesDescription#'))\",\n" +
                                                "    \"MR\": \"'#Modality#' != 'PT' && !('#Modality#' == 'MR' && /^.*MRAC.*$/.test('#SeriesDescription#'))\",\n" +
                                                "    \"default\": \"MR\"\n" +
                                                "}\n";
    Script DEFAULT_SPLIT_PETMR_SESSION_SCRIPT = new Script(SPLIT_PETMR_SESSION_ID,
                                                           "Split PET/MR script",
                                                           "Default implementation of the split PET/MR session script.",
                                                           "groovy", "", DEFAULT_SPLIT_PETMR_SESSION_FILTER);

    /**
     * A convenience test for the existence of a script with the indicated script ID.
     *
     * @param scriptId The ID of the script to test for.
     *
     * @return <b>true</b> if a script with the indicated ID exists, <b>false</b> otherwise.
     */
    boolean hasScript(final String scriptId);

    /**
     * Retrieves the {@link Script} with the indicated script ID.
     *
     * @param scriptId The {@link Script#getScriptId() script ID} of the script to retrieve.
     *
     * @return The script with the indicated scriptId, if it exists, <b>null</b> otherwise.
     */
    Script getByScriptId(final String scriptId);

    List<String> getVersions(final String scriptId);

    Object getVersion(final String scriptId, final String version);

    void writeScriptToFile(final String scriptId, final String filePath);

    Optional<Script> findByScriptIdAndVersion(String scriptId, String version) throws DataFormatException;

    List<Script> findAll();

    void updateScript(String scriptId, Script script);

    void deleteScript(String scriptId);
}
