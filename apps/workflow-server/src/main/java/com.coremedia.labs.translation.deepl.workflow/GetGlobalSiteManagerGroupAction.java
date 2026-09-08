package com.coremedia.labs.translation.deepl.workflow;

import com.coremedia.cap.common.CapPropertyDescriptor;
import com.coremedia.cap.multisite.Site;
import com.coremedia.cap.multisite.SitesService;
import com.coremedia.cap.user.Group;
import com.coremedia.cap.user.UserRepository;
import com.coremedia.cap.workflow.Process;
import com.coremedia.cap.workflow.ProcessDefinition;
import com.coremedia.cap.workflow.Task;
import com.coremedia.cap.workflow.plugin.ActionResult;
import com.coremedia.workflow.common.util.SpringAwareLongAction;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static java.lang.invoke.MethodHandles.lookup;
import static org.slf4j.LoggerFactory.getLogger;

/*
This action retrieves the common site manager groups for a list of sites and stores them in a process variable.
 If the process variable is atomic, only the first group will be stored, and a warning will be logged if there are multiple groups.
 */
public class GetGlobalSiteManagerGroupAction extends SpringAwareLongAction {
  private static final Logger LOG = getLogger(lookup().lookupClass());

  private String siteManagerGroupVariable;
  private String siteVariable;

  public String getSiteManagerGroupVariable() {
    return siteManagerGroupVariable;
  }

  public void setSiteManagerGroupVariable(String siteManagerGroupVariable) {
    this.siteManagerGroupVariable = siteManagerGroupVariable;
  }

  public String getSiteVariable() {
    return siteVariable;
  }

  public void setSiteVariable(String siteVariable) {
    this.siteVariable = siteVariable;
  }

  @Override
  protected Object doExecute(Object params) throws Exception {
    List<String> commonSiteManagerGroupNames = new ArrayList<>();
    SitesService sitesService = getSpringContext().getBean("sitesService", SitesService.class);
    UserRepository userRepository = getSpringContext().getBean(UserRepository.class);
    List<String> siteVariables = (List<String>) params;
    boolean first = true;
    for (String siteId : siteVariables) {
      Site site = sitesService.getSite(siteId);
      if (site == null) {
        continue;
      }
      List<String> managerGroupNames = new ArrayList<>(site.getManagerGroupNames());
      if (first) {
        commonSiteManagerGroupNames.addAll(managerGroupNames);
        first = false;
      } else {
        commonSiteManagerGroupNames.retainAll(managerGroupNames);
      }
    }

    List<Group> commonSiteManagerGroups = new ArrayList<>();
    for (String groupName : commonSiteManagerGroupNames) {
      Group group = userRepository.getGroupByName(groupName);
      if (group != null) {
        commonSiteManagerGroups.add(group);
      }
    }

    return commonSiteManagerGroups;
  }

  @Override
  public ActionResult storeResult(Task task, Object result) {
    checkNotAborted(task);

    if (result instanceof Exception) {
      return storeResultException(task, (Exception) result);
    }

    //noinspection unchecked
    List<Group> siteManagerGroups = (List<Group>) result;

    if (siteManagerGroups == null || siteManagerGroups.isEmpty()) {
      return ActionResult.UNSUCCESSFUL;
    }

    Process process = task.getContainingProcess();
    ProcessDefinition processDefinition = process.getDefinition();
    CapPropertyDescriptor descriptor = processDefinition.getDescriptor(siteManagerGroupVariable);
    if(descriptor == null) {
      throw new IllegalArgumentException("Process does not provide required variable '" + siteManagerGroupVariable + "': " + processDefinition.getName());
    }

    if (descriptor.isAtomic()) {
      if (siteManagerGroups.size() > 1) {
        LOG.warn("Process property {}#{} is atomic, but action found several groups in site indicator. Only first group will be taken: {}",
                processDefinition.getName(),
                siteManagerGroupVariable,
                siteManagerGroups);
      }
      process.set(siteManagerGroupVariable, siteManagerGroups.get(0));
    } else {
      process.set(siteManagerGroupVariable, siteManagerGroups);
    }

    return ActionResult.SUCCESSFUL;
  }

  @Override
  public Object extractParameters(Task task) {
    return task.getContainingProcess().getList(siteVariable);
  }
}
