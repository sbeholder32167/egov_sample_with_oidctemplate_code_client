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

import io.github.sbeholder32167.oidctemplate.client.adapter.ClientLegacySessionAdapter;
import io.github.sbeholder32167.oidctemplate.client.security.OIDCContextUtil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Client의 Legacy Session Adapter 구현체.<br>
 *
 * <p>Legacy Session Adapter를 OIDC Session Manager등에서 이용할 때 사용<br>
 * Example.<br></p>
 *
 * @author sbeholder6684
 * @version 1.0.0
 * @since 2026-07-03
 */
//-- XML Bean 등록
public class EgovSessionAdapterImpl implements ClientLegacySessionAdapter {

    @Override
    public Object getSession(HttpServletRequest request, HttpServletResponse response, Object param) {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Override
    public void setSession(HttpServletRequest request, HttpServletResponse response, Object legacySessionObj, boolean created, Object param) {
        if (created){
            OIDCContextUtil.generateOIDCSecurityContext((Authentication) legacySessionObj, request, response);
        }else{
            OIDCContextUtil.refreshOIDCSecurityContext((Authentication)legacySessionObj, request, response);
        }
    }

    @Override
    public void invalidateSession(HttpServletRequest request, HttpServletResponse response, Object param) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session!= null){
            session.invalidate();
        }
    }
}
