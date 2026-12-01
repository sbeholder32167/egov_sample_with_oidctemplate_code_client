/*
 Copyright 2026 sbeholder6684@gmail.com

 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
    http://www.apache.org/licenses/LICENSE-2.0
 Unless required by applicable law or agreed to in writing,
 software distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and limitations under the License.
 */
package egovframework.rte.tex.adapter;

import io.github.sbeholder32167.oidctemplate.client.adapter.ClientLogoutAdapter;
import io.github.sbeholder32167.oidctemplate.client.tokens.OIDCTokens;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * OIDC Logout 이후 동작시킬 비지니스 로직을 구현한 Class.<br>
 * Example..<br>
 *
 * @author sbeholder6684
 * @version 1.0.0
 * @since 2026-07-03
 */
//-- XML에서 bean으로 등록됨
public class EgovLogoutAdapterImpl implements ClientLogoutAdapter {
    private static final Logger LOGGER = LoggerFactory.getLogger(EgovLogoutAdapterImpl.class);

    @Override
    public void doJobBeforeLogout(HttpServletRequest request, HttpServletResponse response, OIDCTokens oidcTokens) {
        LOGGER.info("Logout begin.");
    }

    @Override
    public void doJobPostLogout(HttpServletResponse response, OIDCTokens oidcTokens) {
        LOGGER.info("Logout complete.");
    }
}
